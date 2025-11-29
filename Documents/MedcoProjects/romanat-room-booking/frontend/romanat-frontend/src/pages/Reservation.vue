<template>
  <div class="max-w-7xl mx-auto p-6">
    <Header 
      title="Reservation Management"
      subtitle="Manage all hotel reservations and bookings."
      search-placeholder="Search reservations by guest name, booking ID, or room number..."
      @search="handleSearch"
    />
    
    <!-- Action Buttons -->
    <div class="flex flex-wrap items-center justify-between gap-4 mb-6">
      <div class="flex flex-1 gap-3 flex-wrap justify-start">
        <ActionButton 
          label="Add Reservation"
          icon="add"
          variant="primary"
          @click="showAddModal = true"
        />
        <ActionButton 
          label="Bulk Check-in"
          icon="login"
          variant="secondary"
          @click="handleBulkCheckIn"
        />
        <ActionButton 
          label="Export Reservations"
          icon="download"
          variant="secondary"
          @click="handleExport"
        />
        <ActionButton 
          label="Filter Reservations"
          icon="filter_list"
          variant="secondary"
          @click="handleFilter"
        />
      </div>
      
      <!-- Date Range Filter -->
      <div class="flex items-center gap-3">
        <div class="flex items-center gap-2">
          <span class="text-sm text-gray-900">From:</span>
          <input 
            type="date" 
            v-model="dateRange.start"
            class="px-3 py-2 border text-black border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
          />
        </div>
        <div class="flex items-center gap-2">
          <span class="text-sm text-gray-600">To:</span>
          <input 
            type="date" 
            v-model="dateRange.end"
            class="px-3 py-2 border text-black border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
          />
        </div>
      </div>
    </div>
    
    <!-- Stats Cards -->
    <section class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
      <MetricCard label="Total Reservations" :value="reservationStats.total" />
      <MetricCard label="Upcoming Check-ins" :value="reservationStats.upcoming" />
      <MetricCard label="Pending Confirmations" :value="reservationStats.pending" />
      <MetricCard label="Cancelled" :value="reservationStats.cancelled" />
    </section>
    
    <!-- Reservation Table -->
    <div class="bg-white border border-gray-200 rounded-xl shadow-sm">
      <div class="border-b border-gray-200 px-6">
        <nav class="-mb-px flex space-x-6">
          <button 
            v-for="tab in tabs" 
            :key="tab.name"
            @click="setActiveTab(tab)"
            :class="tabClasses(tab)"
          >
            {{ tab.name }}
            <span v-if="tab.count" class="ml-2 bg-gray-200 text-gray-600 text-xs px-2 py-1 rounded-full">
              {{ tab.count }}
            </span>
          </button>
        </nav>
      </div>
      
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
          <thead class="bg-gray-50">
            <tr>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                <input type="checkbox" v-model="selectAll" @change="toggleSelectAll" class="rounded border-gray-300 text-primary focus:ring-primary" />
              </th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Booking ID</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Guest Name</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Check-in / Check-out</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Room Type</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Guests</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Total Amount</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
              <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
            </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
            <tr 
              v-for="reservation in paginatedReservations" 
              :key="reservation.id"
              class="hover:bg-gray-50 transition-colors duration-150 cursor-pointer"
              @click="goToReservationDetails(reservation.id)"
            >
              
              <!-- Checkbox -->
              <td class="px-6 py-4 whitespace-nowrap" @click.stop>
                <input 
                  type="checkbox" 
                  v-model="reservation.selected" 
                  class="rounded border-gray-300 text-primary focus:ring-primary"
                />
              </td>

              <!-- Booking ID -->
              <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                #{{ reservation.booking_id || reservation.id }}
              </td>

              <!-- Guest Info -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">
                <div class="font-medium">{{ reservation.customer.first_name +" "+ reservation.customer.last_name }}</div>
                <div class="text-gray-500 text-xs">{{ reservation.email }}</div>
              </td>

              <!-- Dates -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                <div class="font-medium">{{ formatDate(reservation.check_in) }}</div>
                <div class="text-xs">{{ formatDate(reservation.check_out) }}</div>
              </td>

              <!-- Room -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                <div class="font-medium">{{ reservation.room.room_type.name }}</div>
                <div class="text-xs text-gray-400" v-if="reservation.room.room_number">
                  Room {{ reservation.room.room_number }}
                </div>
                <div class="text-xs text-orange-500" v-else>
                  Room not assigned
                </div>
              </td>

              <!-- Guests -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                {{ reservation.number_of_guests }} Guest(s)
              </td>

              <!-- Total -->
              <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                ${{ reservation.total_price || '0.00' }}
              </td>

              <!-- Status -->
              <td class="px-6 py-4 whitespace-nowrap text-sm">
                <span :class="statusClasses(reservation.status)" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium">
                  {{ formatStatus(reservation.status) }}
                </span>
              </td>

              <!-- Actions -->
              <td class="px-6 py-4 whitespace-nowrap text-sm font-medium" @click.stop>
                 <td class="whitespace-nowrap py-4 pl-3 pr-4 text-right text-sm font-medium sm:pr-6">
                  <div class="flex items-center justify-end gap-2">
                    <button @click="$emit('view-guest', guest)" class="p-1.5 text-gray-500 rounded hover:bg-gray-100">
                      <span class="material-symbols-outlined text-xl">visibility</span>
                    </button>
                    <button @click="$emit('edit-guest', guest)" class="p-1.5 text-gray-500 rounded hover:bg-gray-100">
                      <span class="material-symbols-outlined text-xl">edit</span>
                    </button>
                  </div>
                </td>
              </td>

            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- Pagination -->
      <div class="px-6 py-4 border-t border-gray-200 flex items-center justify-between bg-gray-50">
        <div class="text-sm text-gray-500">
          Showing {{ paginationStart }} to {{ paginationEnd }} of {{ filteredReservations.length }} reservations
        </div>

        <div class="flex gap-2">
          <button 
            @click="previousPage"
            :disabled="currentPage === 1"
            class="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            Previous
          </button>

          <button 
            @click="nextPage"
            :disabled="currentPage * itemsPerPage >= filteredReservations.length"
            class="px-4 py-2 border border-gray-300 rounded-lg text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            Next
          </button>
        </div>
      </div>
    </div>

    <!-- Add Reservation Modal -->
    <AddReservationModal 
      :show="showAddModal"
      @close="showAddModal = false"
      @save="handleAddReservation"
    />
  </div>
</template>

<script>
import Header from '../components/staffs/Headers.vue'
import MetricCard from '../components/staffs/MetricCard.vue'
import ActionButton from '../components/staffs/ActionButton.vue'
import AddReservationModal from '../components/modal/AddReservation.vue'
import { createReservation, getReservations,updateReservationStatus } from '../api/auth/reservation'

export default {
  name: 'Reservations',
  components: {
    Header,
    MetricCard,
    ActionButton,
    AddReservationModal
  },
  data() {
    return {
      showAddModal: false,
      activeTab: 'all',
      selectAll: false,
      currentPage: 1,
      itemsPerPage: 10,
       showFilterDialog: false,
    filterCriteria: {
      status: '',
      dateFrom: '',
      dateTo: ''
    },
      dateRange: {
        start: '',
        end: ''
      },
      tabs: [
        { name: 'All', key: 'all', count: 0 },
        { name: 'Confirmed', key: 'confirmed', count: 0 },
        { name: 'Checked-in', key: 'checked_in', count: 0 },
        { name: 'Checked-out', key: 'checked_out', count: 0 },
        { name: 'Cancelled', key: 'cancelled', count: 0 }
      ],
      reservationStats: {
        total: '0',
        upcoming: '0',
        pending: '0',
        cancelled: '0'
      },
      reservations: [],
      searchQuery: ''
    }
  },
  computed: {
    filteredReservations() {
      let filtered = this.reservations
      
      // Filter by search query
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase()
        filtered = filtered.filter(reservation => 
          reservation.guest_name?.toLowerCase().includes(query) ||
          reservation.booking_id?.toString().includes(query) ||
          reservation.room_number?.toString().includes(query)
        )
      }
      
      // Filter by date range
      if (this.dateRange.start && this.dateRange.end) {
        filtered = filtered.filter(reservation => {
          const checkIn = new Date(reservation.check_in)
          const start = new Date(this.dateRange.start)
          const end = new Date(this.dateRange.end)
          return checkIn >= start && checkIn <= end
        })
      }
      
      // Filter by active tab
      if (this.activeTab !== 'all') {
        filtered = filtered.filter(reservation => reservation.status === this.activeTab)
      }
      
      return filtered
    },
    
    paginatedReservations() {
      const start = (this.currentPage - 1) * this.itemsPerPage
      const end = start + this.itemsPerPage
      return this.filteredReservations.slice(start, end)
    },
    
    paginationStart() {
      return (this.currentPage - 1) * this.itemsPerPage + 1
    },
    
    paginationEnd() {
      const end = this.currentPage * this.itemsPerPage
      return end > this.filteredReservations.length ? this.filteredReservations.length : end
    }
  },
  async mounted() {
    await this.loadReservations()
  },
  methods: {
    async loadReservations() {
      try {
        const response = await getReservations()
        this.reservations = response.result.map(reservation => ({
          ...reservation,
          selected: false
        }))
        this.updateStats()
      } catch (error) {
        console.error('Error loading reservations:', error)
        // Fallback to sample data if API fails
        this.reservations = this.getSampleReservations()
        this.updateStats()
      }
    },
    
    updateStats() {
      const stats = {
        total: this.reservations.length,
        upcoming: this.reservations.filter(r => r.status === 'confirmed').length,
        pending: this.reservations.filter(r => r.status === 'pending').length,
        cancelled: this.reservations.filter(r => r.status === 'cancelled').length
      }
      
      this.reservationStats = stats
      
      // Update tab counts
      this.tabs = this.tabs.map(tab => ({
        ...tab,
        count: tab.key === 'all' ? stats.total : 
               tab.key === 'upcoming' ? stats.upcoming :
               tab.key === 'checked_in' ? this.reservations.filter(r => r.status === 'checked_in').length :
               tab.key === 'checked_out' ? this.reservations.filter(r => r.status === 'checked_out').length :
               tab.key === 'cancelled' ? stats.cancelled : 0
      }))
    },
    
    getSampleReservations() {
      return [
        {
          id: 1,
          booking_id: 'RES001',
          guest_name: 'John Smith',
          email: 'john.smith@email.com',
          check_in: '2024-01-15',
          check_out: '2024-01-18',
          room_type: 'Deluxe King',
          room_number: '301',
          number_of_guests: 2,
          total_amount: '450.00',
          status: 'confirmed'
        },
        {
          id: 2,
          booking_id: 'RES002',
          guest_name: 'Sarah Johnson',
          email: 'sarah.j@email.com',
          check_in: '2024-01-20',
          check_out: '2024-01-22',
          room_type: 'Standard Queen',
          room_number: null,
          number_of_guests: 1,
          total_amount: '300.00',
          status: 'pending'
        }
      ]
    },
    
    handleSearch(query) {
      this.searchQuery = query
      this.currentPage = 1
    },
    
    async handleAddReservation(newReservation) {
      try {
        const response = await createReservation(newReservation)
        await this.loadReservations() // Reload reservations to get the updated list
        this.showAddModal = false
        console.log('New reservation added:', response.data)
      } catch (error) {
        console.error('Error adding reservation:', error)
        alert('Failed to add reservation. Please try again.')
      }
    },
    
  async handleBulkCheckIn() {
    const selected = this.reservations.filter(r => r.selected);

    if (!selected.length) {
      alert('Please select reservations to check in.');
      return;
    }

    try {
      // Loop through selected reservations and call API to update status
      for (const res of selected) {
        await updateReservationStatus(res.id, 'checked_in');
      }
      
      // Reload reservations
      await this.loadReservations();

      alert(`${selected.length} reservations checked in successfully!`);
    } catch (err) {
      console.error('Bulk check-in failed:', err);
      alert('Failed to check in reservations. Please try again.');
    }
  },

  handleExport() {
    const selected = this.reservations.filter(r => r.selected);
    const dataToExport = selected.length ? selected : this.reservations;

    if (!dataToExport.length) {
      alert('No reservations to export.');
      return;
    }

    // Convert to CSV
    const headers = ['Reservation ID', 'Guest Name', 'Status', 'Check-In', 'Check-Out'];
    const rows = dataToExport.map(r => [
      `RES-${r.id}`,
      `${r.customer.first_name} ${r.customer.last_name}`,
      r.status,
      r.check_in,
      r.check_out
    ]);

    const csvContent = [headers, ...rows].map(e => e.join(',')).join('\n');

    // Create downloadable file
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.setAttribute('download', 'reservations.csv');
    link.click();
  },

    
    setActiveTab(tab) {
      this.activeTab = tab.key
      this.currentPage = 1
    },
    
    tabClasses(tab) {
      return [
        'whitespace-nowrap py-4 px-1 border-b-2 font-medium text-sm flex items-center transition-colors duration-200',
        this.activeTab === tab.key 
          ? 'border-primary text-primary' 
          : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
      ]
    },
    
    statusClasses(status) {
      const statusMap = {
        'confirmed': 'bg-blue-100 text-blue-800',
        'checked_in': 'bg-green-100 text-green-800',
        'checked_out': 'bg-gray-100 text-gray-800',
        'cancelled': 'bg-red-100 text-red-800',
        'pending': 'bg-yellow-100 text-yellow-800'
      }
      
      return statusMap[status] || 'bg-gray-100 text-gray-800'
    },
    
    formatStatus(status) {
      const statusMap = {
        'confirmed': 'Confirmed',
        'checked_in': 'Checked In',
        'checked_out': 'Checked Out',
        'cancelled': 'Cancelled',
        'pending': 'Pending'
      }
      return statusMap[status] || status
    },
    
    toggleSelectAll() {
      this.reservations.forEach(reservation => {
        reservation.selected = this.selectAll
      })
    },
    
    assignRoom(reservation) {
      console.log('Assign room to:', reservation)
    },
    
    checkIn(reservation) {
      console.log('Check-in:', reservation)
    },
    
    editReservation(reservation) {
      console.log('Edit reservation:', reservation)
    },
    
    viewDetails(reservation) {
      console.log('View details:', reservation)
    },
    
    previousPage() {
      if (this.currentPage > 1) {
        this.currentPage--
      }
    },
    
    nextPage() {
      if (this.currentPage * this.itemsPerPage < this.filteredReservations.length) {
        this.currentPage++
      }
    },
    
    goToReservationDetails(id) {
      this.$router.push(`/staff/reservation/${id}`)
    },
    
    formatDate(dateString) {
      if (!dateString) return 'N/A'
      const date = new Date(dateString)
      return date.toLocaleDateString('en-US', { 
        month: 'short', 
        day: 'numeric',
        year: 'numeric'
      })
    }
  }
}
</script>