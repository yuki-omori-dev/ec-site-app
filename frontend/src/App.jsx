import { useEffect, useState } from 'react'

function App() {
  const [products, setProducts] = useState([])
  const [productsVersion, setProductsVersion] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const userId = 1 // 確認したユーザーIDに変更する
  const [cartMessage, setCartMessage] = useState('')
  const [cartItems, setCartItems] = useState([])
  const [cartLoading, setCartLoading] = useState(true)
  const [cartError, setCartError] = useState('')
  const [cartVersion, setCartVersion] = useState(0)
  const [cartUpdating, setCartUpdating] = useState(false)
  const [order, setOrder] = useState(null)
  const [orderHistory, setOrderHistory] = useState([])
  const [historyLoading, setHistoryLoading] = useState(true)
  const [historyError, setHistoryError] = useState('')
  const [historyVersion, setHistoryVersion] = useState(0)
  const [selectedOrder, setSelectedOrder] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [detailError, setDetailError] = useState('')
  const cartTotal = cartItems.reduce(
      (total, item) => total + item.product.price * item.quantity,
      0,
  )

  // 商品データを取得する
  useEffect(() => {
    async function loadProducts() {
      try {
        const response = await fetch('/api/products')

        if (!response.ok) {
          throw new Error(`商品を取得できませんでした (${response.status})`)
        }

        const data = await response.json()
        setProducts(data)
        setError('')
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    loadProducts()
  }, [productsVersion])

  // カートデータを取得する
  useEffect(() => {
    let active = true

    async function loadCart() {
      try {
        const response = await fetch(`/api/cart/user/${userId}`)

        if (!response.ok) {
          throw new Error(`カートを取得できませんでした (${response.status})`)
        }

        const data = await response.json()

        if (active) {
          setCartItems(data)
          setCartError('')
        }
      } catch (err) {
        if (active) {
          setCartError(err.message)
        }
      } finally {
        if (active) {
          setCartLoading(false)
        }
      }
    }

    loadCart()

    return () => {
      active = false
    }
  }, [userId, cartVersion])

  // 注文履歴を取得する
  useEffect(() => {
    let active = true

    async function loadOrderHistory() {
      try {
        const response = await fetch(`/api/orders?userId=${userId}`)

        if (!response.ok) {
          throw new Error(`注文履歴を取得できませんでした (${response.status})`)
        }

        const data = await response.json()

        if (active) {
          setOrderHistory(data)
          setHistoryError('')
        }
      } catch (err) {
        if (active) {
          setHistoryError(err.message)
        }
      } finally {
        if (active) {
          setHistoryLoading(false)
        }
      }
    }

    loadOrderHistory()

    return () => {
      active = false
    }
  }, [userId, historyVersion])

  // カートに商品を追加する
  async function addToCart(productId) {
    setCartUpdating(true)
    setCartMessage('カートに追加しています...')

    try {
      const response = await fetch('/api/cart', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          userId: userId,
          productId: productId,
          quantity: 1,
        }),
      })

      if (!response.ok) {
        throw new Error(`カートに追加できませんでした (${response.status})`)
      }

      setCartMessage('商品をカートに追加しました')
      setCartLoading(true)
      setCartVersion((version) => version + 1)
    } catch (err) {
      setCartMessage(err.message)
    } finally{
      setCartUpdating(false)
    }
  }

  // カート内の商品の数量を変更する
  async function updateQuantity(cartItemId, quantity) {
    setCartUpdating(true)
    setCartMessage('数量を変更しています...')

    try {
      const response = await fetch(
          `/api/cart/${cartItemId}?quantity=${quantity}`,
          { method: 'PUT' },
      )

      if (!response.ok) {
        throw new Error(`数量を変更できませんでした (${response.status})`)
      }

      setCartMessage('数量を変更しました')
      setCartLoading(true)
      setCartVersion((version) => version + 1)
    } catch (err) {
      setCartMessage(err.message)
    } finally {
      setCartUpdating(false)
    }
  }

  async function removeCartItem(cartItemId) {
    setCartUpdating(true)
    setCartMessage('商品を削除しています...')

    try {
      const response = await fetch(`/api/cart/${cartItemId}`, {
        method: 'DELETE',
      })

      if (!response.ok) {
        throw new Error(`商品を削除できませんでした (${response.status})`)
      }

      setCartMessage('商品をカートから削除しました')
      setCartLoading(true)
      setCartVersion((version) => version + 1)
    } catch (err) {
      setCartMessage(err.message)
    } finally {
      setCartUpdating(false)
    }
  }

  // 注文を作成する
  async function createOrder() {
    setCartUpdating(true)
    setCartMessage('注文を送信しています...')

    try {
      const response = await fetch(`/api/orders?userId=${userId}`, {
        method: 'POST',
      })

      if (!response.ok) {
        throw new Error(`注文の応答を確認してください (${response.status})`)
      }

      const data = await response.json()

      setOrder(data)
      setCartMessage('注文が完了しました')
      setCartLoading(true)
      setCartVersion((version) => version + 1)
      setProductsVersion((version) => version + 1)
      setHistoryLoading(true)
      setHistoryVersion((version) => version + 1)
    } catch (err) {
      setCartMessage(
          `注文結果を確認できませんでした: ${err.message}。再送する前に注文状況を確認してください。`,
      )
    } finally {
      setCartUpdating(false)
    }
  }

  // 注文詳細を取得する
  async function loadOrderDetail(orderId) {
    setDetailLoading(true)
    setDetailError('')
    setSelectedOrder(null)

    try {
      const response = await fetch(
          `/api/orders/${orderId}?userId=${userId}`,
      )

      if (!response.ok) {
        throw new Error(`注文詳細を取得できませんでした (${response.status})`)
      }

      const data = await response.json()
      setSelectedOrder(data)
    } catch (err) {
      setDetailError(err.message)
    } finally {
      setDetailLoading(false)
    }
  }

  if (loading) return <main><p>商品を読み込み中...</p></main>

  return (
    <main>
      <h1>商品一覧</h1>
      {error && <p role="alert">{error}</p>}
      <p role="status">{cartMessage}</p>
      {products.length === 0 ? (
        <p>商品がありません。</p>
      ) : (
        <ul>
          {products.map((product) => (
            <li key={product.id}>
              <h2>{product.name}</h2>
              <p>{product.description}</p>
              <p>価格: {product.price}円</p>
              <p>在庫: {product.stock}</p>
              <button
                  type="button"
                  disabled={cartUpdating || cartLoading}
                  onClick={() => addToCart(product.id)}
              >
                カートに追加
              </button>
            </li>
          ))}
        </ul>
      )}
      <section>
        <h2>カート</h2>

        {cartLoading ? (
            <p>カートを読み込み中...</p>
        ) : cartError ? (
            <p role="alert">{cartError}</p>
        ) : cartItems.length === 0 ? (
            <p>カートは空です。</p>
        ) : (
            <>
            <ul>
              {cartItems.map((item) => (
                  <li key={item.id}>
                    {item.product.name}：{item.quantity}個
                    <p>小計: {item.product.price * item.quantity}円</p>

                    <button
                        type="button"
                        disabled={cartUpdating || item.quantity <= 1}
                        onClick={() => updateQuantity(item.id, item.quantity - 1)}
                    >
                      −
                    </button>

                    <button
                        type="button"
                        disabled={cartUpdating}
                        onClick={() => updateQuantity(item.id, item.quantity + 1)}
                    >
                      ＋
                    </button>

                    <button
                        type="button"
                        disabled={cartUpdating}
                        onClick={() => removeCartItem(item.id)}
                    >
                      削除
                    </button>
                  </li>
              ))}
            </ul>
          <p>合計: {cartTotal}円</p>
              <button
                  type="button"
                  disabled={cartUpdating || cartLoading || Boolean(error)}
                  onClick={createOrder}
              >
                注文する
              </button>
    </>
        )}
      </section>
      {order && (
          <section>
            <h2>注文結果</h2>
            <p>注文番号: {order.orderId}</p>
            <p>合計金額: {order.totalPrice}円</p>

            <ul>
              {order.items.map((item) => (
                  <li key={item.productId}>
                    {item.productName}：{item.quantity}個
                    （単価: {item.priceAtPurchase}円）
                  </li>
              ))}
            </ul>
          </section>
      )}
      <section>
        <h2>注文履歴</h2>

        <button
            type="button"
            disabled={historyLoading}
            onClick={() => {
              setHistoryLoading(true)
              setHistoryVersion((version) => version + 1)
            }}
        >
          履歴を更新
        </button>

        {historyLoading ? (
            <p>注文履歴を読み込み中...</p>
        ) : historyError ? (
            <p role="alert">{historyError}</p>
        ) : orderHistory.length === 0 ? (
            <p>注文履歴はありません。</p>
        ) : (
            <ul>
              {orderHistory.map((historyOrder) => (
                  <li key={historyOrder.orderId}>
                    <p>注文番号: {historyOrder.orderId}</p>
                    <p>注文日時: {historyOrder.orderedAt}</p>
                    <p>合計金額: {historyOrder.totalPrice}円</p>
                    <p>状態: {historyOrder.status}</p>
                    <button
                        type="button"
                        disabled={detailLoading}
                        onClick={() => loadOrderDetail(historyOrder.orderId)}
                    >
                      詳細を見る
                    </button>
                  </li>
              ))}
            </ul>
        )}
        {detailLoading && <p>注文詳細を読み込み中...</p>}
        {detailError && <p role="alert">{detailError}</p>}

        {selectedOrder && (
            <section>
              <h3>注文詳細</h3>
              <p>注文番号: {selectedOrder.orderId}</p>
              <p>合計金額: {selectedOrder.totalPrice}円</p>

              <ul>
                {selectedOrder.items.map((item) => (
                    <li key={item.productId}>
                      {item.productName}：{item.quantity}個
                      （単価: {item.priceAtPurchase}円）
                    </li>
                ))}
              </ul>
            </section>
        )}
      </section>

    </main>
  )
}

export default App