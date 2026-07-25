import { useCallback, useRef, useState } from 'react'

export default function useToast() {
  const [toast, setToast] = useState({ message: '', type: 'success' })
  const timerRef = useRef(null)

  const showToast = useCallback((message, type = 'success') => {
    setToast({ message, type })
    if (timerRef.current) clearTimeout(timerRef.current)
    timerRef.current = setTimeout(() => setToast({ message: '', type }), 2800)
  }, [])

  return { toast, showToast }
}
