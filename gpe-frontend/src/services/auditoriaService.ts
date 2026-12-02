import { api } from './api'
import type { Auditoria } from '../types/auditoria'

export interface AuditoriaFiltros {
  usuario?: string
  operacao?: string
  entidade?: string
  inicio?: string
  fim?: string
}

export const auditoriaService = {
  consultar: (filtros: AuditoriaFiltros = {}) =>
    api.get<Auditoria[]>('/auditorias', { params: filtros }).then((response) => response.data),

  exportarCsv: async (filtros: AuditoriaFiltros = {}) => {
    const response = await api.get<Blob>('/auditorias/export', { params: filtros, responseType: 'blob' })
    const url = URL.createObjectURL(response.data)
    const anchor = document.createElement('a')
    anchor.href = url
    anchor.download = 'auditoria.csv'
    document.body.appendChild(anchor)
    anchor.click()
    anchor.remove()
    URL.revokeObjectURL(url)
  },
}
