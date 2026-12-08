import { useState, type FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { TextField } from '../components/ui/TextField'
import { useAuth } from '../context/AuthContext'
import { tr } from '../i18n/tr'
import { AuthLayout } from '../layouts/AuthLayout'
import { toErrorMessage } from '../utils/errorMessages'
import { validateEmail, validateRequired } from '../utils/validation'

interface FieldErrors {
  email?: string
  password?: string
}

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()

    const errors: FieldErrors = {
      email: validateEmail(email),
      password: validateRequired(password),
    }
    setFieldErrors(errors)
    setFormError(null)
    if (errors.email || errors.password) return

    setSubmitting(true)
    try {
      await login({ email, password })
      // Go back to the page the user originally asked for, if there was one.
      const from = (location.state as { from?: string } | null)?.from
      navigate(from ?? '/dashboard', { replace: true })
    } catch (error) {
      setFormError(toErrorMessage(error))
      setSubmitting(false)
    }
  }

  return (
    <AuthLayout
      title={tr.auth.loginTitle}
      subtitle={tr.auth.loginSubtitle}
      footer={
        <>
          {tr.auth.noAccount}{' '}
          <Link to="/register" className="font-medium text-indigo-600 hover:text-indigo-700">
            {tr.auth.goToRegister}
          </Link>
        </>
      }
    >
      {/* noValidate: we show our own Turkish messages instead of the browser's. */}
      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        {formError && <Alert message={formError} />}
        <TextField
          label={tr.auth.email}
          type="email"
          autoComplete="email"
          value={email}
          onChange={(event) => setEmail(event.target.value)}
          error={fieldErrors.email}
        />
        <TextField
          label={tr.auth.password}
          type="password"
          autoComplete="current-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          error={fieldErrors.password}
        />
        <Button type="submit" fullWidth disabled={submitting}>
          {submitting ? tr.auth.loggingIn : tr.auth.loginButton}
        </Button>
      </form>
    </AuthLayout>
  )
}
