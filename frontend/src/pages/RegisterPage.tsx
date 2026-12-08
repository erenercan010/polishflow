import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { Alert } from '../components/ui/Alert'
import { Button } from '../components/ui/Button'
import { TextField } from '../components/ui/TextField'
import { useAuth } from '../context/AuthContext'
import { tr } from '../i18n/tr'
import { AuthLayout } from '../layouts/AuthLayout'
import { ApiError } from '../services/apiClient'
import { toErrorMessage } from '../utils/errorMessages'
import { validateEmail, validatePassword, validateUsername } from '../utils/validation'

interface FieldErrors {
  username?: string
  email?: string
  password?: string
  passwordConfirm?: string
}

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [username, setUsername] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [passwordConfirm, setPasswordConfirm] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event: FormEvent) {
    event.preventDefault()

    const errors: FieldErrors = {
      username: validateUsername(username),
      email: validateEmail(email),
      password: validatePassword(password),
      passwordConfirm: password === passwordConfirm ? undefined : tr.validation.passwordMismatch,
    }
    setFieldErrors(errors)
    setFormError(null)
    if (Object.values(errors).some(Boolean)) return

    setSubmitting(true)
    try {
      await register({ username: username.trim(), email: email.trim(), password })
      navigate('/dashboard', { replace: true })
    } catch (error) {
      showServerError(error)
      setSubmitting(false)
    }
  }

  /** "Already taken" errors belong next to their field; everything else goes on top. */
  function showServerError(error: unknown) {
    const message = toErrorMessage(error)
    if (error instanceof ApiError && error.code === 'EMAIL_TAKEN') {
      setFieldErrors({ email: message })
    } else if (error instanceof ApiError && error.code === 'USERNAME_TAKEN') {
      setFieldErrors({ username: message })
    } else {
      setFormError(message)
    }
  }

  return (
    <AuthLayout
      title={tr.auth.registerTitle}
      subtitle={tr.auth.registerSubtitle}
      footer={
        <>
          {tr.auth.hasAccount}{' '}
          <Link to="/login" className="font-medium text-indigo-600 hover:text-indigo-700">
            {tr.auth.goToLogin}
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit} noValidate className="space-y-4">
        {formError && <Alert message={formError} />}
        <TextField
          label={tr.auth.username}
          autoComplete="username"
          value={username}
          onChange={(event) => setUsername(event.target.value)}
          error={fieldErrors.username}
        />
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
          autoComplete="new-password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          error={fieldErrors.password}
          hint={tr.auth.passwordHint}
        />
        <TextField
          label={tr.auth.passwordConfirm}
          type="password"
          autoComplete="new-password"
          value={passwordConfirm}
          onChange={(event) => setPasswordConfirm(event.target.value)}
          error={fieldErrors.passwordConfirm}
        />
        <Button type="submit" fullWidth disabled={submitting}>
          {submitting ? tr.auth.registering : tr.auth.registerButton}
        </Button>
      </form>
    </AuthLayout>
  )
}
