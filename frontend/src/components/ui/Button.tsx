import type { ButtonHTMLAttributes } from 'react'
import { buttonClasses, type ButtonVariant } from './buttonClasses'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant
  fullWidth?: boolean
}

export function Button({ variant = 'primary', fullWidth = false, className = '', ...props }: ButtonProps) {
  return <button className={`${buttonClasses(variant, fullWidth)} ${className}`} {...props} />
}
