import { useEffect, useState } from 'react'

function App() {
  const [products, setProducts] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    async function loadProducts() {
      try {
        const response = await fetch('/api/products')

        if (!response.ok) {
          throw new Error(`商品を取得できませんでした (${response.status})`)
        }

        const data = await response.json()
        setProducts(data)
      } catch (err) {
        setError(err.message)
      } finally {
        setLoading(false)
      }
    }

    loadProducts()
  }, [])

  if (loading) return <main><p>商品を読み込み中...</p></main>
  if (error) return <main><p role="alert">{error}</p></main>

  return (
    <main>
      <h1>商品一覧</h1>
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
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}

export default App