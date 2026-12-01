import { api } from './api'
import type { DashboardFiltros, DashboardResumo } from '../types/dashboard'

export const dashboardService = {
  consultar: (filtros: DashboardFiltros = {}) =>
    api.get<DashboardResumo>('/dashboard/resumo', { params: filtros }).then((response) => response.data),
}
