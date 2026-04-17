<template>
  <div class="product-detail">
    <div class="card">
      <el-row :gutter="30">
        <el-col :span="10">
          <el-image :src="product.image" fit="cover" class="main-image" />
        </el-col>
        <el-col :span="14">
          <h1 class="product-name">{{ product.name }}</h1>
          <p class="product-desc">{{ product.description }}</p>
          <div class="price-section">
            <span class="label">价格</span>
            <span class="price">¥{{ product.price }}</span>
          </div>
          <div class="spec-section">
            <span class="label">规格</span>
            <span>{{ product.spec }}</span>
          </div>
          <div class="stock-section">
            <span class="label">库存</span>
            <span>{{ product.stock }}件</span>
          </div>
          <div class="quantity-section">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock" />
          </div>
          <div class="action-section">
            <el-button type="primary" size="large" class="btn-primary" @click="addToCart">
              加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">
              立即购买
            </el-button>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { addToCart as addCartApi } from '@/api/cart'

const route = useRoute()
const router = useRouter()
const product = ref({})
const quantity = ref(1)

const loadDetail = async () => {
  const res = await getProductDetail(route.params.id)
  product.value = res.data
}

const addToCart = async () => {
  await addCartApi({
    productId: product.value.id,
    spec: product.value.spec,
    quantity: quantity.value
  })
  ElMessage.success('已加入购物车')
}

const buyNow = async () => {
  await addToCart()
  router.push('/cart')
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="scss" scoped>
.product-detail {
  .main-image {
    width: 100%;
    height: 400px;
    border-radius: 8px;
  }

  .product-name {
    font-size: 24px;
    font-weight: 600;
    margin-bottom: 15px;
    color: #333;
  }

  .product-desc {
    color: #666;
    margin-bottom: 20px;
    line-height: 1.8;
  }

  .price-section,
  .spec-section,
  .stock-section,
  .quantity-section {
    display: flex;
    align-items: center;
    margin-bottom: 20px;

    .label {
      width: 80px;
      color: #999;
    }

    .price {
      font-size: 28px;
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .action-section {
    margin-top: 30px;
    display: flex;
    gap: 15px;

    .btn-primary {
      width: 180px;
    }

    .el-button {
      width: 180px;
    }
  }
}
</style>
