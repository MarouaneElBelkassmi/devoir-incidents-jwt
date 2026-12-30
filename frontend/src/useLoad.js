import { useCallback, useEffect, useState } from 'react';
import { readError } from './services/api.js';

/** Charge des données au montage. load doit être une fonction stable. */
export default function useLoad(load) {
  const [state, setState] = useState({ data: null, error: null });

  const reload = useCallback(async () => {
    try {
      setState({ data: await load(), error: null });
    } catch (e) {
      setState({ data: null, error: readError(e) });
    }
  }, [load]);

  useEffect(() => {
    let active = true;
    load().then(
      (data) => active && setState({ data, error: null }),
      (e) => active && setState({ data: null, error: readError(e) }),
    );
    return () => {
      active = false;
    };
  }, [load]);

  return { ...state, reload };
}
