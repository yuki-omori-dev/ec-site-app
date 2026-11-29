## テーブル設計
- users:複数のカート詳細(cart_items)や複数の注文(orders)を持つ
- cart_items:どのユーザー(user_id)がどの商品(product_id)を何個(quantity)カートに入れているかを管理する
- orders:どのユーザー(user_id)が合計いくら(total_price)で注文したかの、1回の注文全体の概要
- order_items:どの注文(order_id)の中にどの商品(product_id)が、購入当時の価格(price_at_purchase)で何個(quantity)含まれていたかの詳細

このメモは進捗記録用なのでいつでも削除してOK
