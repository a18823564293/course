<template>
  <router-view v-slot="{ Component }">
    <transition name="page-fade-slide" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>
