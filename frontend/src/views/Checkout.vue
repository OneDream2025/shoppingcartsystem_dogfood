<template>
  <div class="checkout-page">
    <div class="card">
      <h2 class="page-title">确认订单</h2>

      <div class="section">
        <h3 class="section-title">收货地址</h3>
        <div v-if="addressList.length === 0" class="no-address">
          <p>暂无收货地址，请先添加</p>
          <el-button type="primary" @click="showAddressDialog">添加地址</el-button>
        </div>
        <el-radio-group v-model="selectedAddressId" class="address-list">
          <el-radio
            class="address-item"
            :class="{ active: selectedAddressId === addr.id }"
            :label="addr.id"
            v-for="addr in addressList"
            :key="addr.id"
          >
            <div class="address-info">
              <p>
                <span class="receiver">{{ addr.receiver }}</span>
                <span class="phone">{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault === 1" size="small" type="success">默认</el-tag>
              </p>
              <p class="detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}</p>
            </div>
          </el-radio>
        </el-radio-group>
      </div>

      <div class="section">
        <h3 class="section-title">商品清单</h3>
        <el-table :data="cartList" style="width: 100%">
          <el-table-column label="商品信息">
            <template #default="{ row }">
              <div class="product-info">
                <img :src="row.productImage" class="product-image" />
                <div class="product-detail">
                  <p class="product-name">{{ row.productName }}</p>
                  <p class="product-spec" v-if="row.spec">规格：{{ row.spec }}</p>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="数量" width="100">
            <template #default="{ row }">{{ row.quantity }}</template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
      </div>

      <div class="section">
        <h3 class="section-title">支付方式</h3>
        <el-radio-group v-model="payType">
          <el-radio :label="1">支付宝</el-radio>
          <el-radio :label="2">微信支付</el-radio>
        </el-radio-group>
      </div>

      <div class="section">
        <h3 class="section-title">订单备注</h3>
        <el-input v-model="remark" type="textarea" :rows="3" placeholder="选填，可以告诉卖家您的特殊需求" />
      </div>

      <div class="order-summary">
        <div class="summary-item">
          <span>商品总额：</span>
          <span>¥{{ totalPrice }}</span>
        </div>
        <div class="summary-item total">
          <span>应付金额：</span>
          <span class="price">¥{{ totalPrice }}</span>
        </div>
        <el-button type="primary" size="large" class="submit-btn" @click="submitOrder">
          提交订单
        </el-button>
      </div>
    </div>

    <el-dialog title="添加地址" v-model="addressDialogVisible" width="500px">
      <el-form :model="addressForm" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiver" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="addressForm.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="addressForm.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="addressForm.district" placeholder="请输入区县" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detailAddress" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCartList } from '@/api/cart'
import { getAddressList, addAddress } from '@/api/address'
import { createOrder } from '@/api/order'

const router = useRouter()
const cartList = ref([])
const addressList = ref([])
const selectedAddressId = ref(null)
const payType = ref(1)
const remark = ref('')
const addressDialogVisible = ref(false)
const addressForm = ref({
  receiver: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})

const totalPrice = computed(() => {
  return cartList.value
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
    .toFixed(2)
})

const loadCartList = async () => {
  const res = await getCartList()
  cartList.value = res.data.filter(item => item.selected === 1)
}

const loadAddressList = async () => {
  const res = await getAddressList()
  addressList.value = res.data
  
  if (addressList.value.length > 0) {
    const defaultAddr = addressList.value.find(addr => addr.isDefault === 1)
    selectedAddressId.value = defaultAddr ? defaultAddr.id : addressList.value[0].id
  }
}

const showAddressDialog = () => {
  addressForm.value = {
    receiver: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: 0
  }
  addressDialogVisible.value = true
}

const saveAddress = async () => {
  try {
    await addAddress(addressForm.value)
    ElMessage.success('地址添加成功')
    addressDialogVisible.value = false
    loadAddressList()
  } catch (e) {
    console.error('添加地址失败:', e)
  }
}

const submitOrder = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  
  try {
    const res = await createOrder({
      addressId: selectedAddressId.value,
      payType: payType.value,
      remark: remark.value
    })
    
    ElMessage.success('订单创建成功')
    router.push(`/orders`)
  } catch (e) {
    console.error('创建订单失败:', e)
    ElMessage.error('创建订单失败，请重试')
  }
}

onMounted(() => {
  loadCartList()
  loadAddressList()
})
</script>

<style lang="scss" scoped>
.checkout-page {
  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 15px;
    color: #333;
  }

  .section {
    margin-bottom: 30px;
  }

  .no-address {
    text-align: center;
    padding: 30px;
    border: 1px dashed #ddd;
    border-radius: 4px;
    color: #999;
  }

  .address-list {
    :deep(.el-radio) {
      display: flex;
      align-items: center;
      padding: 15px;
      border: 1px solid #eee;
      border-radius: 4px;
      margin-bottom: 10px;
      cursor: pointer;
      width: 100%;

      &.active {
        border-color: #667eea;
        background: #f0f4ff;
      }

      .address-info {
        margin-left: 10px;
        flex: 1;

        p {
          margin: 5px 0;
        }

        .receiver {
          font-weight: bold;
          margin-right: 10px;
        }

        .phone {
          color: #666;
        }

        .detail {
          color: #666;
          font-size: 14px;
        }
      }
    }
  }

  .product-info {
    display: flex;
    align-items: center;

    .product-image {
      width: 60px;
      height: 60px;
      object-fit: cover;
      border-radius: 4px;
      margin-right: 15px;
    }

    .product-detail {
      text-align: left;

      .product-name {
        font-size: 14px;
        color: #333;
        margin-bottom: 5px;
      }

      .product-spec {
        font-size: 12px;
        color: #999;
      }
    }
  }

  .order-summary {
    border-top: 2px solid #eee;
    padding-top: 20px;

    .summary-item {
      display: flex;
      justify-content: flex-end;
      align-items: center;
      margin-bottom: 10px;
      font-size: 14px;
      gap: 10px;

      &.total {
        font-size: 18px;
        font-weight: bold;
        margin-bottom: 20px;

        .price {
          color: #f56c6c;
          font-size: 24px;
        }
      }
    }

    .submit-btn {
      width: 100%;
      height: 50px;
      font-size: 16px;
    }
  }
}
</style>
