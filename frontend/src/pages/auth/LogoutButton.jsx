
import { useNavigate } from 'react-router-dom'

function LogoutButton() {
  const navigate = useNavigate()

  const handleLogout = () => {
    sessionStorage.removeItem('token')
    navigate('/login', { replace: true })
  }

  return (
    <button type="button" onClick={handleLogout}>
      Logout
    </button>
  )
}

export default LogoutButton
