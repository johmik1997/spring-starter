<template>
  <div class="p-8">
    <PageHeader 
      title="Guest Management"
      subtitle="View, search, and manage all guest information."
      action-text="Add New Guest"
      @add-guest="handleAddGuest"
    />

    <!-- Search + Filters -->
    <div class="mt-8 flex flex-col gap-4">
      <SearchBar 
        placeholder="Search by name, email, or phone..."
        @search="handleSearch"
      />
      <FilterChips 
        :active-filter="activeFilter"
        :counts="guestCounts"
        @filter-change="handleFilterChange"
        @filter-click="handleFilterClick"
        @export-click="handleExport"
      />
    </div>

    <GuestTable 
      :guests="paginatedGuests"
      @view-guest="handleViewGuest"
      @edit-guest="handleEditGuest"
    />

    <Pagination 
      :current-page="currentPage"
      :items-per-page="itemsPerPage"
      :total-items="filteredGuests.length"
      @previous-page="previousPage"
      @next-page="nextPage"
    />

    <AddGuestModal 
      :show="showAddGuestModal"
      @close="handleCloseModal"
      @save="handleSaveGuest"
    />
  </div>
</template>

<script>
import PageHeader from '../components/staffs/PageHeader.vue'
import SearchBar from '../components/staffs/SearchBar.vue'
import FilterChips from '../components/staffs/FilterChips.vue'
import GuestTable from '../components/staffs/GuestTable.vue'
import Pagination from '../components/staffs/Pagination.vue'
import AddGuestModal from '../components/modal/AddNewGuste.vue'

import { fetchCustomers } from '../api/auth/loginApi'

export default {
  name: 'GuestManagement',

  components: {
    PageHeader,
    SearchBar,
    FilterChips,
    GuestTable,
    Pagination,
    AddGuestModal
  },

  data() {
    return {
      showAddGuestModal: false,
      activeFilter: 'all',
      currentPage: 1,
      itemsPerPage: 10,
      searchQuery: '',
      customers: [] // fetched from API
    }
  },

  async mounted() {
    try {
      const data = await fetchCustomers();
      this.customers = data.result; // assign the array
    } catch (err) {
      if (err.detail) {
        console.warn("Auth error:", err.detail);
      } else {
        console.error("Network error:", err);
      }
    }
  },

  computed: {
    guestCounts() {
      const counts = { all: 0, current: 0, past: 0, vip: 0 }
      const customersOnly = this.customers.filter(c => c.role?.name === "Customer")

      counts.all = customersOnly.length
      counts.current = customersOnly.filter(c => c.status?.toLowerCase() === 'active').length
      counts.past = customersOnly.filter(c => c.status?.toLowerCase() === 'pending').length
      counts.vip = customersOnly.filter(c => c.is_vip).length // if VIP field exists

      return counts
    },

    filteredGuests() {
      let guests = this.customers.filter(c => c.role?.name === "Customer");

      // Search filter
      if (this.searchQuery) {
        const q = this.searchQuery.toLowerCase()
        guests = guests.filter(g =>
          g.first_name?.toLowerCase().includes(q) ||
          g.last_name?.toLowerCase().includes(q) ||
          g.email?.toLowerCase().includes(q) ||
          g.phone?.includes(q)
        )
      }

      // Status filter - FIXED: use the same filter keys as in FilterChips
      if (this.activeFilter !== 'all') {
        guests = guests.filter(g => {
          const status = g.status?.toLowerCase() || ''
          if (this.activeFilter === 'current') return status === 'active'
          if (this.activeFilter === 'past') return status === 'pending'
          if (this.activeFilter === 'vip') return g.is_vip
          return true
        })
      }

      return guests
    },

    // Pagination
    paginatedGuests() {
      const start = (this.currentPage - 1) * this.itemsPerPage
      const end = start + this.itemsPerPage
      return this.filteredGuests.slice(start, end)
    }
  },

  methods: {
    handleFilterChange(filter) {
      this.activeFilter = filter
      this.currentPage = 1
    },

    handleSearch(query) {
      this.searchQuery = query
      this.currentPage = 1
    },

    handleFilterClick() {
      console.log('Advanced filters clicked')
    },

    handleExport() {
      console.log('Export clicked')
    },

    handleAddGuest() {
      this.showAddGuestModal = true
    },

    handleCloseModal() {
      this.showAddGuestModal = false
    },

    handleSaveGuest() {
      // After saving, refresh customer list
      this.mounted()
      this.showAddGuestModal = false
    },

    handleViewGuest(guest) {
      console.log('Viewing guest:', guest)
    },

    handleEditGuest(guest) {
      console.log('Editing guest:', guest)
    },

    previousPage() {
      if (this.currentPage > 1) this.currentPage--
    },

    nextPage() {
      if (this.currentPage * this.itemsPerPage < this.filteredGuests.length) {
        this.currentPage++
      }
    }
  }
}
</script>