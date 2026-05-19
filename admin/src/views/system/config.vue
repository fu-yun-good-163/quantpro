<template>
  <div class="config-list">
    <div class="card">
      <div class="card-header">
        <span class="card-title">
          <el-icon><Setting /></el-icon>
          系统配置
        </span>
      </div>
      <div class="card-body">
        <el-form :model="configForm" label-width="120px">
          <el-divider content-position="left">基础设置</el-divider>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="平台名称">
                <el-input v-model="configForm.siteName" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="平台域名">
                <el-input v-model="configForm.siteDomain" placeholder="https://..." />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="新用户注册送体验金">
                <el-input-number
                  v-model="configForm.newUserBonus"
                  :min="0"
                  :max="100"
                  style="width: 100%;"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="每日提币最大额度 (USDT)">
                <el-input-number
                  v-model="configForm.dailyWithdrawLimit"
                  :min="100"
                  :max="100000"
                  style="width: 100%;"
                />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="手续费率 (%)">
                <el-input-number
                  v-model="configForm.feeRate"
                  :min="0.1"
                  :max="5"
                  :step="0.1"
                  style="width: 100%;"
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="邀请返佣比例 (%)">
                <el-input-number
                  v-model="configForm.inviteCommission"
                  :min="1"
                  :max="50"
                  style="width: 100%;"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">功能开关</el-divider>
          <el-row :gutter="24">
            <el-col :span="8">
              <el-form-item label="开放注册">
                <el-switch v-model="configForm.enableRegister" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="允许充值">
                <el-switch v-model="configForm.enableRecharge" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="允许提现">
                <el-switch v-model="configForm.enableWithdraw" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="8">
              <el-form-item label="允许开单交易">
                <el-switch v-model="configForm.enableTrade" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="强制开启 KYC">
                <el-switch v-model="configForm.forceKyc" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="新用户必须绑定手机号">
                <el-switch v-model="configForm.forcePhone" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-divider content-position="left">版本与风控</el-divider>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="当前前端版本号">
                <el-input v-model="configForm.appVersion" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="维护模式">
                <el-switch v-model="configForm.maintenanceMode" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="24">
            <el-col :span="24">
              <el-form-item label="风控封禁 IP 列表">
                <el-input
                  v-model="configForm.bannedIps"
                  type="textarea"
                  :rows="4"
                  placeholder="每行一个 IP，支持 CIDR（例如 192.168.1.1 或 192.168.0.0/16）"
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item>
            <el-button type="primary" @click="handleSave">保存配置</el-button>
            <el-button>重置</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Setting } from '@element-plus/icons-vue'

const loading = ref(false)

const configForm = reactive({
  siteName: 'QuantPro',
  siteDomain: 'https://quantpro.io',
  newUserBonus: 10,
  dailyWithdrawLimit: 10000,
  feeRate: 0.2,
  inviteCommission: 20,
  enableRegister: true,
  enableRecharge: true,
  enableWithdraw: true,
  enableTrade: true,
  forceKyc: false,
  forcePhone: true,
  appVersion: '2.5.0',
  maintenanceMode: false,
  bannedIps: '192.168.1.100\n10.0.0.0/8\n203.0.113.42'
})

const handleSave = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
    ElMessage.success('配置已保存')
  }, 500)
}

onMounted(() => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 300)
})
</script>
