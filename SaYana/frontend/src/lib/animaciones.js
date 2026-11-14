import { useLocalStorage } from './prefs.js'

export function useAnimaciones() {
  const [animaciones, setAnimaciones] = useLocalStorage('sayana.animaciones', true)
  return { animaciones, setAnimaciones }
}
