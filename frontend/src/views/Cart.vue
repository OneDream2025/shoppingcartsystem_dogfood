<template>
  <div class="cart-page">
    <div class="card">
      <h2 class="page-title">我的购物车</h2>
      
      <div v-if="cartList.length === 0" class="empty-cart">
        <el-empty description="购物车空空如亦" />
        <el-button type="primary" @click="$router.push('/')">去逛逛</el-button>
      </div>

      <div v-else>
        <el-table :data="cartList" style="width: 100%">
          <el-table-column width="55">
            <template #header>
              <el-checkbox :checked="isAllSelected" @change="handleSelectAll" />
            </template>
            <template #default="{ row }">
              <el-checkbox :checked="row.selected === 1" @change="(val) => handleSelectChange(row, val)" />
            </template>
          </el-table-column>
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
            <template #default="{ row }">
              <span class="price">¥{{ row.price }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="150">
            <template #default="{ row }">
              <el-input-number v-model="row.quantity" :min="1" :max="row.stock" @change="(val) => handleQuantityChange(val, row)" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">
              <span class="price">¥{{ (row.price * row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button type="text" @click="handleDelete(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <div class="footer-left">
            <el-checkbox :checked="isAllSelected" @change="handleSelectAll">全选</el-checkbox>
            <span class="selected-count">已选{{ selectedCount }}件</span>
          </div>
          <div class="footer-right">
            <span class="total-label">合计：</span>
            <span class="total-price">¥{{ totalPrice }}</span>
            <el-button type="primary" size="large" class="checkout-btn" @click="goCheckout">
              结算
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartList, updateCart, deleteCart as deleteCartApi, selectAll } from '@/api/cart'

const router = useRouter()
const cartList = ref([])

const isAllSelected = computed(() => {
  if (cartList.value.length === 0) return false
  return cartList.value.every(item => item.selected === 1)
})

const selectedCount = computed(() => {
  return cartList.value.filter(item => item.selected === 1).length
})

const totalPrice = computed(() => {
  return cartList.value
    .filter(item => item.selected === 1)
    .reduce((sum, item) => sum + item.price * item.quantity, 0)
    .toFixed(2)
})

const loadCartList = async () => {
  const res = await getCartList()
  cartList.value = res.data
}

const handleSelectAll = async (val) => {
  const selected = val ? 1 : 0
  await selectAll(selected)
  cartList.value.forEach(item => {
    item.selected = selected
  })
}

const handleSelectChange = async (row, val) => {
  const selected = val ? 1 : 0
  row.selected = selected
  await updateCart({
    cartId: row.id,
    selected: selected
  })
}

const handleQuantityChange = async (val, row) => {
  await updateCart({
    cartId: row.id,
    quantity: val
  })
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCartApi(id)
    ElMessage.success('删除成功')
    loadCartList()
  } catch (e) {
    console.log('取消删除')
  }
}

const goCheckout = () => {
  if (selectedCount.value === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  router.push('/checkout')
}

onMounted(() => {
  loadCartList()
})
</script>

<style lang="scss" scoped>
.cart-page {
  .empty-cart {
    text-align: center;
    padding: 60px 0;
  }

  .product-info {
    display: flex;
    align-items: center;

    .product-image {
      width: 80px;
      height: 80px;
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

  .price {
    color: #f56c6c;
    font-weight: bold;
  }

  .cart-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    border-top: 1px solid #eee;
    margin-top: 20px;
    background: #f9f9f9;
    border-radius: 0 0 8px 8px;

    .footer-left {
      display: flex;
      align-items: center;
      gap: 20px;

      .selected-count {
        color: #666;
      }
    }

    .footer-right {
      display: flex;
      align-items: center;
      gap: 20px;

      .total-label {
        font-size: 14px;
        color: #666;
      }

      .total-price {
        font-size: 24px;
        color: #f56c6c;
        font-weight: bold;
      }

      .checkout-btn {
        width: 120px;
      }
    }
  }
}
</style>
