<template>
  <div class="address-page">
    <div class="card">
      <div class="header">
        <h2 class="page-title">收货地址管理</h2>
        <el-button type="primary" @click="showAddDialog">添加地址</el-button>
      </div>

      <el-table :data="addressList" style="width: 100%">
        <el-table-column label="收货人" width="120" prop="receiver" />
        <el-table-column label="手机号" width="150" prop="phone" />
        <el-table-column label="地址">
          <template #default="{ row }">
            {{ row.province }}{{ row.city }}{{ row.district }}{{ row.detailAddress }}
          </template>
        </el-table-column>
        <el-table-column label="默认地址" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isDefault === 1" size="small" type="success">是</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="text" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="text" size="small" @click="handleDelete(row.id)">删除</el-button>
            <el-button type="text" size="small" @click="setDefault(row.id)" v-if="row.isDefault !== 1">
              设为默认
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog :title="isEdit ? '编辑地址' : '添加地址'" v-model="dialogVisible" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="form.receiver" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="form.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="form.district" placeholder="请输入区县" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="form.detailAddress" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAddressList, addAddress, updateAddress, deleteAddress as deleteAddressApi, setDefaultAddress } from '@/api/address'

const addressList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({
  id: null,
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})

const loadAddressList = async () => {
  const res = await getAddressList()
  addressList.value = res.data
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = {
    id: null,
    receiver: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: 0
  }
  dialogVisible.value = true
}

const showEditDialog = (addr) => {
  isEdit.value = true
  form.value = { ...addr }
  dialogVisible.value = true
}

const saveAddress = async () => {
  try {
    if (isEdit.value) {
      await updateAddress(form.value)
      ElMessage.success('编辑成功')
    } else {
      await addAddress(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadAddressList()
  } catch (e) {
    console.error('保存地址失败:', e)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddressApi(id)
    ElMessage.success('删除成功')
    loadAddressList()
  } catch (e) {
    console.log('取消删除')
  }
}

const setDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('设置成功')
    loadAddressList()
  } catch (e) {
    console.error('设置默认地址失败:', e)
  }
}

onMounted(() => {
  loadAddressList()
})
</script>

<style lang="scss" scoped>
.address-page {
  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
  }
}
</style>
