import { useId } from 'react';

/** Champ de formulaire avec libellé et message d'erreur du backend. */
export default function Field({ label, error, as: Tag = 'input', children, ...props }) {
  const id = useId();
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      <Tag id={id} aria-invalid={!!error} aria-describedby={error ? `${id}-e` : undefined} {...props}>
        {children}
      </Tag>
      {error && <span id={`${id}-e`} className="field-error">{error}</span>}
    </div>
  );
}
