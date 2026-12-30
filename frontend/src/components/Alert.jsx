export default function Alert({ type = 'error', children }) {
  return children ? <p className={`alert ${type}`} role={type === 'error' ? 'alert' : 'status'}>{children}</p> : null;
}
