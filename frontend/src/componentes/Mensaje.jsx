/**
 * Muestra un aviso de éxito o de error. Si no hay texto, no dibuja nada.
 *
 * @param {{ tipo: 'exito' | 'error', texto: string }} props
 */
function Mensaje({ tipo, texto }) {
  if (!texto) {
    return null;
  }
  return (
    <p className={`mensaje mensaje--${tipo}`} role={tipo === 'error' ? 'alert' : 'status'}>
      {texto}
    </p>
  );
}

export default Mensaje;