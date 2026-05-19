import request from '@/utils/request'

export const login = (data) => {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export const getUserInfo = () => {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

export const getUserList = (params) => {
  return request({
    url: '/admin/users',
    method: 'get',
    params
  })
}

export const updateUserStatus = (id, data) => {
  return request({
    url: `/admin/users/${id}/status`,
    method: 'put',
    data
  })
}

export const createUser = (data) => {
  return request({
    url: '/admin/users',
    method: 'post',
    data
  })
}

export const getKycList = (params) => {
  return request({
    url: '/admin/auth/list',
    method: 'get',
    params
  })
}

export const approveKyc = (id) => {
  return request({
    url: `/admin/auth/${id}/approve`,
    method: 'put'
  })
}

export const rejectKyc = (id, data) => {
  return request({
    url: `/admin/auth/${id}/reject`,
    method: 'put',
    data
  })
}

export const getVipList = (params) => {
  return request({
    url: '/admin/vip',
    method: 'get',
    params
  })
}

export const grantVip = (data) => {
  return request({
    url: '/admin/vip/grant',
    method: 'post',
    data
  })
}

export const getApiKeyList = (params) => {
  return request({
    url: '/admin/apikeys',
    method: 'get',
    params
  })
}

export const toggleApiKey = (id, enabled) => {
  return request({
    url: `/admin/apikeys/${id}`,
    method: 'put',
    data: { enabled }
  })
}

export const deleteApiKey = (id) => {
  return request({
    url: `/admin/apikeys/${id}`,
    method: 'delete'
  })
}

export const getStrategyList = (params) => {
  return request({
    url: '/admin/strategies',
    method: 'get',
    params
  })
}

export const createStrategy = (data) => {
  return request({
    url: '/admin/strategies',
    method: 'post',
    data
  })
}

export const updateStrategy = (id, data) => {
  return request({
    url: `/admin/strategies/${id}`,
    method: 'put',
    data
  })
}

export const toggleStrategyStatus = (id, active) => {
  return request({
    url: `/admin/strategies/${id}/status`,
    method: 'put',
    data: { active }
  })
}

export const approveStrategy = (id) => {
  return request({
    url: `/admin/strategies/${id}/approve`,
    method: 'put'
  })
}

export const rejectStrategy = (id) => {
  return request({
    url: `/admin/strategies/${id}/reject`,
    method: 'put'
  })
}

export const onlineStrategy = (id) => {
  return request({
    url: `/admin/strategies/${id}/online`,
    method: 'put'
  })
}

export const offlineStrategy = (id) => {
  return request({
    url: `/admin/strategies/${id}/offline`,
    method: 'put'
  })
}

export const getOrderList = (params) => {
  return request({
    url: '/admin/orders',
    method: 'get',
    params
  })
}

export const getRechargeList = (params) => {
  return request({
    url: '/admin/recharge',
    method: 'get',
    params
  })
}

export const getWithdrawList = (params) => {
  return request({
    url: '/admin/withdraw',
    method: 'get',
    params
  })
}

export const auditWithdraw = (id, data) => {
  return request({
    url: `/admin/withdraw/${id}/audit`,
    method: 'post',
    data
  })
}

export const getNoticeList = (params) => {
  return request({
    url: '/admin/notices',
    method: 'get',
    params
  })
}

export const createNotice = (data) => {
  return request({
    url: '/admin/notices',
    method: 'post',
    data
  })
}

export const updateNotice = (id, data) => {
  return request({
    url: `/admin/notices/${id}`,
    method: 'put',
    data
  })
}

export const offlineNotice = (id) => {
  return request({
    url: `/admin/notices/${id}/offline`,
    method: 'put'
  })
}

export const publishNotice = (id) => {
  return request({
    url: `/admin/notices/${id}/publish`,
    method: 'put'
  })
}

export const getFaqList = (params) => {
  return request({
    url: '/admin/faqs',
    method: 'get',
    params
  })
}

export const createFaq = (data) => {
  return request({
    url: '/admin/faqs',
    method: 'post',
    data
  })
}

export const updateFaq = (id, data) => {
  return request({
    url: `/admin/faqs/${id}`,
    method: 'put',
    data
  })
}

export const deleteFaq = (id) => {
  return request({
    url: `/admin/faqs/${id}`,
    method: 'delete'
  })
}

export const getSystemConfig = () => {
  return request({
    url: '/admin/config',
    method: 'get'
  })
}

export const saveSystemConfig = (data) => {
  return request({
    url: '/admin/config',
    method: 'post',
    data
  })
}

export const getAdminList = (params) => {
  return request({
    url: '/admin/admins',
    method: 'get',
    params
  })
}

export const createAdmin = (data) => {
  return request({
    url: '/admin/admins',
    method: 'post',
    data
  })
}

export const updateAdmin = (id, data) => {
  return request({
    url: `/admin/admins/${id}`,
    method: 'put',
    data
  })
}

export const getLogList = (params) => {
  return request({
    url: '/admin/logs',
    method: 'get',
    params
  })
}

export const getDashboardStats = () => {
  return request({
    url: '/admin/dashboard/stats',
    method: 'get'
  })
}

export const getDashboardChart = (type) => {
  return request({
    url: '/admin/dashboard/chart',
    method: 'get',
    params: { type }
  })
}
