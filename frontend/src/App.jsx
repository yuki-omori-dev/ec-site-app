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
  const cartTotal = cartItems.reduce(
      (total, item) => total + item.product.price * item.quantity,
      0,
  )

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
    } catch (err) {
      setCartMessage(
          `注文結果を確認できませんでした: ${err.message}。再送する前に注文状況を確認してください。`,
      )
    } finally {
      setCartUpdating(false)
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

    </main>
  )
}

export default App