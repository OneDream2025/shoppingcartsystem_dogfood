<template>
  <div class="order-page">
    <div class="card">
      <h2 class="page-title">我的订单</h2>

      <el-tabs v-model="activeStatus" @tab-change="handleStatusChange">
        <el-tab-pane label="全部" :name="null" />
        <el-tab-pane label="待支付" :name="1" />
        <el-tab-pane label="已支付" :name="2" />
        <el-tab-pane label="待发货" :name="3" />
        <el-tab-pane label="已发货" :name="4" />
        <el-tab-pane label="已完成" :name="5" />
        <el-tab-pane label="已取消" :name="6" />
      </el-tabs>

      <div v-if="orderList.length === 0" class="empty-order">
        <el-empty description="暂无订单" />
      </div>

      <div v-else>
        <div class="order-item" v-for="order in orderList" :key="order.id" @click="goDetail(order.id)">
          <div class="order-header">
            <span class="order-no">订单号：{{ order.orderNo }}</span>
            <span class="order-time">{{ order.createTime }}</span>
            <el-tag :type="getStatusType(order.status)" size="small">{{ order.statusDesc }}</el-tag>
          </div>
          <div class="order-body">
            <div class="order-products">
              <div class="product-item" v-for="item in order.items" :key="item.productId">
                <img :src="item.productImage" class="product-image" />
                <div class="product-info">
                  <p class="product-name">{{ item.productName }}</p>
                  <p class="product-spec" v-if="item.spec">规格：{{ item.spec }}</p>
                </div>
                <div class="product-price">
                  <p>¥{{ item.price }}</p>
                  <p class="text-muted">x{{ item.quantity }}</p>
                </div>
              </div>
            </div>
            <div class="order-amount">
              <p class="text-muted">共{{ order.items.reduce((sum, item) => sum + item.quantity, 0) }}件商品</p>
              <p class="amount">实付：<span class="price">¥{{ order.payAmount }}</span></p>
            </div>
          </div>
        </div>

        <el-pagination
          class="pagination"
          background
          layout="prev, pager, next, total"
          :total="total"
          :page-size="10"
          :current-page="pageNum"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderPage } from '@/api/order'

const router = useRouter()
const orderList = ref([])
const activeStatus = ref(null)
const pageNum = ref(1)
const total = ref(0)

const statusTypes = {
  1: 'warning',
  2: 'primary',
  3: 'info',
  4: '',
  5: 'success',
  6: 'danger'
}

const getStatusType = (status) => {
  return statusTypes[status] || ''
}

const loadOrders = async () => {
  const res = await getOrderPage({
    pageNum: pageNum.value,
    pageSize: 10,
    status: activeStatus.value
  })
  orderList.value = res.data.records.map(order => ({
    ...order,
    items: []
  }))
  total.value = res.data.total
}

const handleStatusChange = () => {
  pageNum.value = 1
  loadOrders()
}

const handlePageChange = (page) => {
  pageNum.value = page
  loadOrders()
}

const goDetail = (id) => {
  router.push(`/order/${id}`)
}

onMounted(() => {
  loadOrders()
})
</script>

<style lang="scss" scoped>
.order-page {
  .empty-order {
    text-align: center;
    padding: 60px 0;
  }

  .order-item {
    border: 1px solid #eee;
    border-radius: 8px;
    margin-bottom: 20px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
    }

    .order-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 20px;
      background: #f9f9f9;
      border-bottom: 1px solid #eee;

      .order-no {
        font-size: 14px;
      }

      .order-time {
        font-size: 14px;
        color: #999;
      }
    }

    .order-body {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px;

      .order-products {
        flex: 1;
        display: flex;
        gap: 20px;

        .product-item {
          display: flex;
          align-items: center;
          gap: 10px;

          .product-image {
            width: 60px;
            height: 60px;
            object-fit: cover;
            border-radius: 4px;
          }

          .product-info {
            width: 200px;

            .product-name {
              font-size: 14px;
              margin-bottom: 5px;
            }

            .product-spec {
              font-size: 12px;
              color: #999;
            }
          }

          .product-price {
            text-align: right;

            p {
              margin: 5px 0;
            }
          }
        }
      }

      .order-amount {
        text-align: right;

        .amount {
          margin-top: 10px;
          font-size: 14px;

          .price {
            font-size: 18px;
            color: #f56c6c;
            font-weight: bold;
          }
        }
      }
    }
  }

  .pagination {
    text-align: center;
    margin-top: 20px;
  }

  .text-muted {
    color: #999;
    font-size: 12px;
  }
}
</style>
