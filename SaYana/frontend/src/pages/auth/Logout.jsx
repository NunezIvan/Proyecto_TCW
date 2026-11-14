import { useEffect } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../../lib/auth.jsx'

export default function Logout() {
  const { signOut } = useAuth()

  useEffect(() => {
    signOut()
  }, [signOut])

  return <Navigate to="/" replace />
}
