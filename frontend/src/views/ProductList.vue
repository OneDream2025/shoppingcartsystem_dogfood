<template>
  <div class="product-page">
    <el-row :gutter="20">
      <el-col :span="6">
        <div class="card">
          <h3 class="sidebar-title">商品分类</h3>
          <el-tree
            :data="categories"
            :props="defaultProps"
            @node-click="handleCategoryClick"
            highlight-current
            node-key="id"
            :default-expanded-keys="[1]"
          />
        </div>
      </el-col>
      <el-col :span="18">
        <div class="card">
          <div class="search-bar">
            <el-input
              v-model="keyword"
              placeholder="搜索商品"
              style="width: 300px"
              clearable
              @clear="search"
              @keyup.enter.native="search"
            >
              <el-button slot="append" icon="el-icon-search" @click="search"></el-button>
            </el-input>
          </div>
          <el-row :gutter="20">
            <el-col :span="6" v-for="product in products" :key="product.id">
              <div class="product-card" @click="goDetail(product.id)">
                <img :src="product.image" class="product-image" lazy-load />
                <p class="product-name">{{ product.name }}</p>
                <p class="product-price">¥{{ product.price }}</p>
                <el-button type="primary" size="small" class="add-btn" @click.stop="addToCart(product)">
                  加入购物车
                </el-button>
              </div>
            </el-col>
          </el-row>
          <el-pagination
            class="pagination"
            background
            layout="prev, pager, next, total"
            :total="total"
            :page-size="pageSize"
            :current-page="pageNum"
            @current-change="handlePageChange"
          />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategoryTree, getProductPage } from '@/api/product'
import { addToCart as addCartApi } from '@/api/cart'

const router = useRouter()
const categories = ref([])
const products = ref([])
const keyword = ref('')
const categoryId = ref(null)
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const defaultProps = {
  children: 'children',
  label: 'name'
}

const loadCategories = async () => {
  const res = await getCategoryTree()
  categories.value = res.data
}

const loadProducts = async () => {
  const res = await getProductPage({
    keyword: keyword.value,
    categoryId: categoryId.value,
    pageNum: pageNum.value,
    pageSize: pageSize.value
  })
  products.value = res.data.records
  total.value = res.data.total
}

const handleCategoryClick = (data) => {
  categoryId.value = data.id
  pageNum.value = 1
  loadProducts()
}

const handlePageChange = (page) => {
  pageNum.value = page
  loadProducts()
}

const search = () => {
  pageNum.value = 1
  loadProducts()
}

const goDetail = (id) => {
  router.push(`/product/${id}`)
}

const addToCart = async (product) => {
  await addCartApi({
    productId: product.id,
    spec: product.spec,
    quantity: 1
  })
  ElMessage.success('已加入购物车')
}

onMounted(() => {
  loadCategories()
  loadProducts()
})
</script>

<style lang="scss" scoped>
.product-page {
  .sidebar-title {
    font-size: 16px;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #eee;
  }

  .search-bar {
    margin-bottom: 20px;
  }

  .product-card {
    cursor: pointer;
    padding: 10px;
    border: 1px solid #eee;
    border-radius: 8px;
    margin-bottom: 20px;
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      transform: translateY(-2px);
    }

    .product-image {
      width: 100%;
      height: 180px;
      object-fit: cover;
      border-radius: 4px;
    }

    .product-name {
      font-size: 14px;
      margin: 10px 0;
      height: 40px;
      overflow: hidden;
      color: #333;
    }

    .product-price {
      font-size: 18px;
      color: #f56c6c;
      font-weight: bold;
    }

    .add-btn {
      width: 100%;
      margin-top: 10px;
    }
  }

  .pagination {
    text-align: center;
    margin-top: 20px;
  }
}
</style>
