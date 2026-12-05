import html
import os
import smtplib
from datetime import datetime
from decimal import Decimal
from email.message import EmailMessage

import mysql.connector
import requests
from flask import Flask, g, jsonify, request

USER_SERVICE = "http://localhost:8001"
BOOK_SERVICE = "http://localhost:8002"
PORT = 8003
BILLS_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "bills")

SMTP_USER = os.environ.get("SMTP_USER")
SMTP_PASSWORD = os.environ.get("SMTP_PASSWORD")

app = Flask(__name__)


def connect():
	return mysql.connector.connect(host="localhost", user="root", password="", database="orders_db")


def require_auth(role=None):
	def decorator(f):
		def wrapper(*args, **kwargs):
			token = request.headers.get("Authorization", "")
			try:
				r = requests.get(f"{USER_SERVICE}/auth/validate", headers={"Authorization": token}, timeout=3)
			except requests.RequestException:
				return jsonify(error="User service unavailable"), 503
			if r.status_code != 200:
				return jsonify(error="Not authenticated"), 401
			g.user = r.json()
			g.token = token
			if role and g.user["role"] != role:
				return jsonify(error="Forbidden"), 403
			return f(*args, **kwargs)
		wrapper.__name__ = f.__name__
		return wrapper
	return decorator


def to_json(order, items):
	return {
		"order_id": order["order_id"],
		"user_id": order["user_id"],
		"total": float(order["total"]),
		"payment_status": order["payment_status"],
		"bill_path": order["bill_path"],
		"created_at": order["created_at"].strftime("%Y-%m-%d %H:%M:%S"),
		"items": [
			{
				"book_id": i["book_id"],
				"title": i["title"],
				"author": i["author"],
				"unit_price": float(i["unit_price"]),
				"quantity": i["quantity"],
				"subtotal": float(i["unit_price"] * i["quantity"]),
			}
			for i in items
		],
	}


def load_orders(cur, where="", params=()):
	cur.execute(f"SELECT * FROM orders {where} ORDER BY order_id DESC", params)
	orders = cur.fetchall()
	if not orders:
		return []
	ids = [o["order_id"] for o in orders]
	cur.execute(f"SELECT * FROM order_items WHERE order_id IN ({', '.join(['%s'] * len(ids))}) ORDER BY order_item_id", ids)
	items = {}
	for item in cur.fetchall():
		items.setdefault(item["order_id"], []).append(item)
	return [to_json(o, items.get(o["order_id"], [])) for o in orders]


def build_bill(order, customer):
	rows = "".join(
		f"<tr><td>{html.escape(i['title'])}</td><td>{html.escape(i['author'])}</td>"
		f"<td class='n'>${i['unit_price']:.2f}</td><td class='n'>{i['quantity']}</td>"
		f"<td class='n'>${i['subtotal']:.2f}</td></tr>"
		for i in order["items"]
	)
	return f"""<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<title>Bill - Order #{order['order_id']}</title>
<style>
	body {{ font-family: Arial, sans-serif; margin: 40px; color: #222; }}
	table {{ border-collapse: collapse; width: 100%; margin-top: 20px; }}
	th, td {{ border: 1px solid #ccc; padding: 8px; text-align: left; }}
	th {{ background: #f2f2f2; }}
	.n {{ text-align: right; }}
	.total {{ font-weight: bold; }}
</style>
</head>
<body>
<h1>Online Bookstore - Bill</h1>
<p><b>Order ID:</b> {order['order_id']}<br>
<b>Date:</b> {order['created_at']}<br>
<b>Customer:</b> {html.escape(customer['username'])} ({html.escape(customer['email'])})<br>
<b>Payment status:</b> {order['payment_status']}</p>
<table>
<tr><th>Title</th><th>Author</th><th class="n">Price</th><th class="n">Qty</th><th class="n">Subtotal</th></tr>
{rows}
<tr class="total"><td colspan="4" class="n">Total due</td><td class="n">${order['total']:.2f}</td></tr>
</table>
</body>
</html>
"""


def email_bill(to_address, order_id, bill_html):
	if not SMTP_USER or not SMTP_PASSWORD:
		return False
	msg = EmailMessage()
	msg["Subject"] = f"Your Online Bookstore bill - Order #{order_id}"
	msg["From"] = SMTP_USER
	msg["To"] = to_address
	msg.set_content(f"Thank you for your order. Your bill for order #{order_id} is attached.")
	msg.add_attachment(bill_html.encode("utf-8"), maintype="text", subtype="html", filename=f"bill_{order_id}.html")
	try:
		with smtplib.SMTP_SSL("smtp.gmail.com", 465, timeout=10) as smtp:
			smtp.login(SMTP_USER, SMTP_PASSWORD)
			smtp.send_message(msg)
		return True
	except (smtplib.SMTPException, OSError) as e:
		print(f"Email failed for order {order_id}: {e}")
		return False


@app.post("/orders")
@require_auth(role="customer")
def create_order():
	items = (request.get_json(silent=True) or {}).get("items")
	if not isinstance(items, list) or not items:
		return jsonify(error="items must be a non-empty list"), 400

	try:
		r = requests.post(f"{BOOK_SERVICE}/books/purchase", json={"items": items}, headers={"Authorization": g.token}, timeout=5)
	except requests.RequestException:
		return jsonify(error="Book service unavailable"), 503
	if r.status_code != 200:
		return jsonify(r.json()), r.status_code
	purchased = r.json()

	total = sum(Decimal(str(p["unit_price"])) * p["quantity"] for p in purchased)

	conn = connect()
	try:
		cur = conn.cursor(dictionary=True)
		cur.execute("INSERT INTO orders (user_id, total) VALUES (%s, %s)", (g.user["user_id"], total))
		order_id = cur.lastrowid
		cur.executemany(
			"INSERT INTO order_items (order_id, book_id, title, author, unit_price, quantity) VALUES (%s, %s, %s, %s, %s, %s)",
			[(order_id, p["book_id"], p["title"], p["author"], p["unit_price"], p["quantity"]) for p in purchased],
		)
		bill_path = f"bills/bill_{order_id}.html"
		cur.execute("UPDATE orders SET bill_path = %s WHERE order_id = %s", (bill_path, order_id))
		conn.commit()
		order = load_orders(cur, "WHERE order_id = %s", (order_id,))[0]
	finally:
		conn.close()

	bill_html = build_bill(order, g.user)
	os.makedirs(BILLS_DIR, exist_ok=True)
	with open(os.path.join(BILLS_DIR, f"bill_{order_id}.html"), "w", encoding="utf-8") as f:
		f.write(bill_html)

	order["email_sent"] = email_bill(g.user["email"], order_id, bill_html)
	return jsonify(order), 201


@app.get("/orders")
@require_auth()
def list_orders():
	conn = connect()
	try:
		cur = conn.cursor(dictionary=True)
		if g.user["role"] == "manager":
			orders = load_orders(cur)
		else:
			orders = load_orders(cur, "WHERE user_id = %s", (g.user["user_id"],))
	finally:
		conn.close()
	return jsonify(orders)


@app.put("/orders/<int:order_id>/status")
@require_auth(role="manager")
def update_status(order_id):
	status = (request.get_json(silent=True) or {}).get("payment_status")
	if status not in ("Pending", "Paid"):
		return jsonify(error="payment_status must be 'Pending' or 'Paid'"), 400
	conn = connect()
	try:
		cur = conn.cursor(dictionary=True)
		cur.execute("UPDATE orders SET payment_status = %s WHERE order_id = %s", (status, order_id))
		conn.commit()
		orders = load_orders(cur, "WHERE order_id = %s", (order_id,))
	finally:
		conn.close()
	if not orders:
		return jsonify(error="Order not found"), 404
	return jsonify(orders[0])


@app.get("/orders/<int:order_id>/bill")
@require_auth(role="manager")
def get_bill(order_id):
	path = os.path.join(BILLS_DIR, f"bill_{order_id}.html")
	if not os.path.exists(path):
		conn = connect()
		try:
			orders = load_orders(conn.cursor(dictionary=True), "WHERE order_id = %s", (order_id,))
		finally:
			conn.close()
		if not orders:
			return jsonify(error="Order not found"), 404
		customer = {"username": f"User #{orders[0]['user_id']}", "email": "not on file"}
		os.makedirs(BILLS_DIR, exist_ok=True)
		with open(path, "w", encoding="utf-8") as f:
			f.write(build_bill(orders[0], customer))
	with open(path, encoding="utf-8") as f:
		return f.read(), 200, {"Content-Type": "text/html; charset=utf-8"}


if __name__ == "__main__":
	app.run(port=PORT, threaded=True)
