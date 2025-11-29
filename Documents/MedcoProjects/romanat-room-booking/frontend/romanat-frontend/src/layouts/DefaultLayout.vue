<template>
  <div class="flex">

    <Sidebar
      class="fixed top-0 left-0 h-screen w-64 bg-white shadow-md border-r"
    />

    <div class="flex flex-col flex-1 ml-64 min-h-screen">

      <header
        class="h-16 bg-white border-b shadow-sm flex items-center justify-between px-6 sticky top-0 z-40"
      >
              <div class="flex items-center">
          <slot name="title">
            <h1 class="text-xl font-semibold text-gray-800">Dashboard</h1>
          </slot>
        </div>

        <div class="flex items-center gap-6">

          <button class="relative hover:text-black">
            <span class="material-symbols-outlined text-gray-600 text-2xl">
              notifications
            </span>
            <span
              class="absolute -top-1 -right-1 bg-red-600 text-white text-xs px-1 rounded-full"
            >3</span>
          </button>

          <!-- Profile dropdown -->
          <div class="relative group">
            <button class="flex items-center gap-2">
              <img
                src="https://i.pravatar.cc/40"
                class="w-10 h-10 rounded-full border"
              />
              <span class="material-symbols-outlined text-gray-600">
                expand_more
              </span>
            </button>

            <!-- Dropdown -->
            <div
              class="absolute right-0 mt-2 bg-white border rounded-lg shadow-lg w-48 py-2 opacity-0 invisible
                     group-hover:opacity-100 group-hover:visible transition"
            >
              <a class="block px-4 py-2 text-black hover:bg-gray-100 cursor-pointer">Profile</a>
              <a class="block px-4 py-2 text-black hover:bg-gray-100 cursor-pointer">Settings</a>
              <hr />
              <a class="block px-4 py-2 text-black hover:bg-gray-100 cursor-pointer">Logout</a>
            </div>
          </div>
        </div>
      </header>
      <main class="p-8">
        <slot />
      </main>

    </div>
  </div>
</template>

<script>
import Sidebar from '../components/staffs/Sidebar.vue'

export default {
  name: 'DefaultLayout',
  components: { Sidebar }
}
</script>
