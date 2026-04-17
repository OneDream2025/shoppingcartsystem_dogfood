<template>
  <div id="app">
    <header class="header">
      <div class="container">
        <div class="logo">🛒 电商购物车系统</div>
        <nav class="nav">
          <router-link to="/">商品列表</router-link>
          <router-link to="/cart">购物车</router-link>
          <router-link to="/orders">我的订单</router-link>
          <router-link to="/addresses">收货地址</router-link>
        </nav>
      </div>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
</script>

<style lang="scss">
#app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  .container {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    height: 60px;
  }

  .logo {
    font-size: 20px;
    font-weight: bold;
  }

  .nav {
    display: flex;
    gap: 30px;

    a {
      color: white;
      text-decoration: none;
      padding: 8px 0;
      border-bottom: 2px solid transparent;
      transition: all 0.3s;

      &:hover, &.router-link-active {
        border-bottom-color: white;
      }
    }
  }
}

.main {
  flex: 1;
  background: #f5f5f5;
  padding: 20px;
}
</style>
