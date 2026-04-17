<template>
  <div class="order-detail-page" v-loading="loading">
    <div class="card" v-if="order">
      <h2 class="page-title">订单详情</h2>

      <div class="order-header">
        <div class="order-status">
          <el-tag :type="getStatusType(order.status)" size="large">{{ getStatusText(order.status) }}</el-tag>
        </div>
        <div class="order-actions" v-if="order.status === 1">
          <el-button type="danger" @click="cancelOrder">取消订单</el-button>
          <el-button type="primary">去支付</el-button>
        </div>
        <div class="order-actions" v-if="order.status === 2">
          <el-button type="primary">确认收货</el-button>
        </div>
      </div>

      <div class="section">
        <h3 class="section-title">收货信息</h3>
        <div class="address-info">
          <p>
            <span class="label">收货人：</span>
            <span>{{ order.receiver }}</span>
            <span class="phone">{{ order.phone }}</span>
          </p>
          <p>
            <span class="label">收货地址：</span>
            <span>{{ order.address }}</span>
          </p>
        </div>
      </div>

      <div class="section">
        <h3 class="section-title">订单信息</h3>
        <el-table :data="order.items" style="width: 100%">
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

      <div class="order-summary">
        <div class="summary-item">
          <span>订单编号：</span>
          <span>{{ order.orderNo }}</span>
        </div>
        <div class="summary-item">
          <span>下单时间：</span>
          <span>{{ order.createTime }}</span>
        </div>
        <div class="summary-item">
          <span>支付方式：</span>
          <span>{{ order.payType === 1 ? '支付宝' : '微信支付' }}</span>
        </div>
        <div class="summary-item" v-if="order.remark">
          <span>订单备注：</span>
          <span>{{ order.remark }}</span>
        </div>
        <div class="summary-item total">
          <span>订单金额：</span>
          <span class="price">¥{{ order.totalAmount }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder as cancelOrderApi } from '@/api/order'

const route = useRoute()
const loading = ref(true)
const order = ref(null)

const getStatusText = (status) => {
  const map = {
    1: '待支付',
    2: '已支付',
    3: '已发货',
    4: '已完成',
    5: '已取消'
  }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = {
    1: 'warning',
    2: 'primary',
    3: 'info',
    4: 'success',
    5: 'danger'
  }
  return map[status] || 'info'
}

const loadOrderDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data
  } finally {
    loading.value = false
  }
}

const cancelOrder = async () => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelOrderApi(route.params.id)
    ElMessage.success('取消成功')
    loadOrderDetail()
  } catch (e) {
    console.log('取消操作')
  }
}

onMounted(() => {
  loadOrderDetail()
})
</script>

<style lang="scss" scoped>
.order-detail-page {
  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    background: #f9f9f9;
    border-radius: 8px;
    margin-bottom: 20px;
  }

  .section-title {
    font-size: 16px;
    font-weight: bold;
    margin-bottom: 15px;
    color: #333;
  }

  .section {
    margin-bottom: 30px;
  }

  .address-info {
    padding: 15px;
    background: #f5f7fa;
    border-radius: 4px;

    p {
      margin: 8px 0;

      .label {
        color: #666;
        margin-right: 10px;
      }

      .phone {
        margin-left: 20px;
        color: #666;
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

        .price {
          color: #f56c6c;
          font-size: 24px;
        }
      }
    }
  }
}
</style>
