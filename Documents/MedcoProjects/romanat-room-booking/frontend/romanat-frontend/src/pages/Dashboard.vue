<template>
  <div class="min-h-screen bg-gray-50 p-6">
    <!-- Header -->
    <div class="mb-8">
      <div class="flex items-center justify-between">
        <div>
          <h1 class="text-3xl font-bold text-gray-900">Receptionist Dashboard</h1>
          <p class="text-gray-600 mt-2">Today's overview of guests and room status</p>
          <div class="flex items-center gap-2 mt-2 text-sm text-gray-500">
            <span class="material-symbols-outlined text-lg">calendar_today</span>
            <span>{{ currentDate }}</span>
            <span class="mx-2">•</span>
            <span class="material-symbols-outlined text-lg">schedule</span>
            <span>{{ currentTime }}</span>
          </div>
        </div>
        <div class="flex items-center gap-4">
          <!-- Quick Stats -->
          <div class="hidden md:flex items-center gap-6 text-sm">
            <div class="text-right">
              <p class="text-gray-600">Shift</p>
              <p class="font-semibold text-gray-900">Morning (7AM - 3PM)</p>
            </div>
            <div class="text-right">
              <p class="text-gray-600">Receptionist</p>
              <p class="font-semibold text-gray-900">Sarah Johnson</p>
            </div>
          </div>
          <button class="p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded-lg transition-colors">
            <span class="material-symbols-outlined">notifications</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Main Grid Layout -->
    <div class="grid grid-cols-1 xl:grid-cols-4 gap-6">
      <!-- Left Column - Metrics & Quick Actions -->
      <div class="xl:col-span-3 space-y-6">
        <!-- Metric Cards Grid -->
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
          <MetricCard 
            label="Expected Arrivals" 
            :value="metrics.expectedArrivals"
            icon="flight_land"
            trend="up"
            trendValue="12%"
            color="blue"
          />
          <MetricCard 
            label="Expected Departures" 
            :value="metrics.expectedDepartures"
            icon="flight_takeoff"
            trend="down"
            trendValue="5%"
            color="green"
          />
          <MetricCard 
            label="Rooms Occupied" 
            :value="metrics.roomsOccupied"
            :total="metrics.totalRooms"
            icon="hotel"
            trend="stable"
            color="purple"
          />
          <MetricCard 
            label="Rooms Available" 
            :value="metrics.roomsAvailable"
            icon="meeting_room"
            trend="up"
            trendValue="8%"
            color="teal"
          />
          <MetricCard 
            label="In-House Guests" 
            :value="metrics.inHouseGuests"
            icon="group"
            trend="up"
            trendValue="15%"
            color="orange"
          />
          <MetricCard 
            label="Pending Check-ins" 
            :value="metrics.pendingCheckins"
            icon="pending"
            trend="up"
            trendValue="20%"
            color="red"
          />
          <MetricCard 
            label="VIP Guests" 
            :value="metrics.vipGuests"
            icon="star"
            trend="stable"
            color="yellow"
          />
          <MetricCard 
            label="Revenue Today" 
            :value="`$${metrics.revenueToday}`"
            icon="attach_money"
            trend="up"
            trendValue="18%"
            color="emerald"
          />
        </div>

        <!-- Quick Actions Bar -->
        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
          <h3 class="text-lg font-semibold text-gray-900 mb-4">Quick Actions</h3>
          <div class="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4">
            <ActionButton 
              label="New Reservation" 
              icon="add" 
              variant="primary" 
              @click="handleNewReservation"
              class="h-20"
            />
            <ActionButton 
              label="Check-in" 
              icon="login" 
              variant="secondary" 
              @click="handleCheckIn"
              class="h-20"
            />
            <ActionButton 
              label="Check-out" 
              icon="logout" 
              variant="secondary" 
              @click="handleCheckOut"
              class="h-20"
            />
            <ActionButton 
              label="Calendar" 
              icon="event" 
              variant="secondary" 
              @click="handleViewCalendar"
              class="h-20"
            />
            <ActionButton 
              label="Room Status" 
              icon="bed" 
              variant="secondary" 
              @click="handleRoomStatus"
              class="h-20"
            />
            <ActionButton 
              label="Guest Search" 
              icon="search" 
              variant="secondary" 
              @click="handleGuestSearch"
              class="h-20"
            />
          </div>
        </div>

        <!-- Today's Reservations Section -->
        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 overflow-hidden">
          <div class="border-b border-gray-200 p-6">
            <div class="flex items-center justify-between">
              <div>
                <h3 class="text-lg font-semibold text-gray-900">Today's Reservations</h3>
                <p class="text-gray-600 mt-1">Arrivals, departures, and in-house guests</p>
              </div>
              <div class="flex items-center gap-3">
                <div class="relative">
                  <input
                    v-model="searchQuery"
                    type="text"
                    placeholder="Search reservations..."
                    class="pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-primary/50 focus:border-transparent"
                  >
                  <span class="material-symbols-outlined absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400">
                    search
                  </span>
                </div>
                <button class="p-2 text-gray-500 hover:text-gray-700 hover:bg-gray-100 rounded-lg transition-colors">
                  <span class="material-symbols-outlined">filter_list</span>
                </button>
              </div>
            </div>
          </div>

          <!-- Reservation Tabs -->
          <div class="border-b border-gray-200">
            <nav class="flex -mb-px">
              <button
                v-for="tab in reservationTabs"
                :key="tab.id"
                @click="activeReservationTab = tab.id"
                class="px-6 py-4 border-b-2 font-medium text-sm transition-colors duration-300 flex items-center gap-2"
                :class="activeReservationTab === tab.id
                  ? 'border-primary text-primary'
                  : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'"
              >
                <span class="material-symbols-outlined text-lg">{{ tab.icon }}</span>
                {{ tab.name }}
                <span :class="tabBadgeClasses(tab.count)" class="ml-1">
                  {{ tab.count }}
                </span>
              </button>
            </nav>
          </div>

          <!-- Reservations Table -->
          <ReservationTable
            :reservations="filteredReservations"
            :active-tab="activeReservationTab"
            @check-in="checkInGuest"
            @check-out="checkOutGuest"
            @view-details="viewReservation"
            @edit-reservation="editReservation"
            @cancel-reservation="cancelReservation"
          />

          <!-- Empty State -->
          <div v-if="filteredReservations.length === 0" class="text-center py-12">
            <span class="material-symbols-outlined text-6xl text-gray-300 mb-4">meeting_room</span>
            <h3 class="text-lg font-medium text-gray-900 mb-2">No reservations found</h3>
            <p class="text-gray-500 mb-4">Try adjusting your search or create a new reservation</p>
            <button 
              @click="handleNewReservation"
              class="bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary/90 transition-colors flex items-center gap-2 mx-auto"
            >
              <span class="material-symbols-outlined">add</span>
              New Reservation
            </button>
          </div>
        </div>
      </div>

      <!-- Right Column - Sidebar -->
      <div class="space-y-6">
        <!-- Today's Overview -->
        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
          <h3 class="text-lg font-semibold text-gray-900 mb-4">Today's Overview</h3>
          <div class="space-y-4">
            <div class="flex items-center justify-between p-3 bg-blue-50 rounded-lg">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-blue-600">flight_land</span>
                <div>
                  <p class="font-medium text-blue-900">Arrivals</p>
                  <p class="text-sm text-blue-700">{{ metrics.expectedArrivals }} guests</p>
                </div>
              </div>
              <span class="text-blue-600 font-semibold">{{ arrivalTimeRange }}</span>
            </div>
            
            <div class="flex items-center justify-between p-3 bg-green-50 rounded-lg">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-green-600">flight_takeoff</span>
                <div>
                  <p class="font-medium text-green-900">Departures</p>
                  <p class="text-sm text-green-700">{{ metrics.expectedDepartures }} guests</p>
                </div>
              </div>
              <span class="text-green-600 font-semibold">{{ departureTimeRange }}</span>
            </div>
            
            <div class="flex items-center justify-between p-3 bg-purple-50 rounded-lg">
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-purple-600">hotel</span>
                <div>
                  <p class="font-medium text-purple-900">Occupancy</p>
                  <p class="text-sm text-purple-700">{{ occupancyRate }}% occupied</p>
                </div>
              </div>
              <div class="w-16 bg-purple-200 rounded-full h-2">
                <div 
                  class="bg-purple-600 h-2 rounded-full" 
                  :style="{ width: occupancyRate + '%' }"
                ></div>
              </div>
            </div>
          </div>
        </div>

        <!-- Quick Room Status -->
        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
          <h3 class="text-lg font-semibold text-gray-900 mb-4">Room Status</h3>
          <div class="space-y-3">
            <div 
              v-for="status in roomStatuses" 
              :key="status.type"
              class="flex items-center justify-between p-3 rounded-lg border"
              :class="status.borderColor"
            >
              <div class="flex items-center gap-3">
                <span class="material-symbols-outlined text-lg" :class="status.iconColor">
                  {{ status.icon }}
                </span>
                <span class="font-medium" :class="status.textColor">{{ status.label }}</span>
              </div>
              <span class="font-semibold" :class="status.textColor">{{ status.count }}</span>
            </div>
          </div>
        </div>

        <!-- Recent Activity -->
        <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-6">
          <h3 class="text-lg font-semibold text-gray-900 mb-4">Recent Activity</h3>
          <div class="space-y-4">
            <div 
              v-for="activity in recentActivities" 
              :key="activity.id"
              class="flex items-start gap-3 p-3 hover:bg-gray-50 rounded-lg transition-colors"
            >
              <span class="material-symbols-outlined text-gray-400 mt-0.5" :class="activity.iconColor">
                {{ activity.icon }}
              </span>
              <div class="flex-1">
                <p class="text-sm font-medium text-gray-900">{{ activity.message }}</p>
                <p class="text-xs text-gray-500 mt-1">{{ activity.time }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- VIP Alerts -->
        <div v-if="vipAlerts.length > 0" class="bg-white rounded-2xl shadow-sm border border-yellow-200 p-6">
          <h3 class="text-lg font-semibold text-yellow-900 mb-4 flex items-center gap-2">
            <span class="material-symbols-outlined">star</span>
            VIP Alerts
          </h3>
          <div class="space-y-3">
            <div 
              v-for="alert in vipAlerts" 
              :key="alert.id"
              class="p-3 bg-yellow-50 border border-yellow-200 rounded-lg"
            >
              <p class="text-sm font-medium text-yellow-900">{{ alert.guestName }}</p>
              <p class="text-xs text-yellow-700 mt-1">{{ alert.message }}</p>
              <p class="text-xs text-yellow-600 mt-2">{{ alert.time }}</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Quick Stats Footer -->
    <div class="mt-8 grid grid-cols-2 md:grid-cols-4 gap-4 text-center">
      <div class="bg-white p-4 rounded-xl border border-gray-200">
        <p class="text-2xl font-bold text-gray-900">{{ metrics.totalGuestsToday }}</p>
        <p class="text-sm text-gray-600">Total Guests Today</p>
      </div>
      <div class="bg-white p-4 rounded-xl border border-gray-200">
        <p class="text-2xl font-bold text-gray-900">{{ metrics.averageStay }}</p>
        <p class="text-sm text-gray-600">Avg. Stay (nights)</p>
      </div>
      <div class="bg-white p-4 rounded-xl border border-gray-200">
        <p class="text-2xl font-bold text-gray-900">{{ metrics.walkIns }}</p>
        <p class="text-sm text-gray-600">Walk-in Reservations</p>
      </div>
      <div class="bg-white p-4 rounded-xl border border-gray-200">
        <p class="text-2xl font-bold text-gray-900">${{ metrics.revenueToday }}</p>
        <p class="text-sm text-gray-600">Today's Revenue</p>
      </div>
    </div>
  </div>
</template>

<script>
import Header from '../components/staffs/Headers.vue'
import MetricCard from '../components/staffs/MetricCard.vue'
import ActionButton from '../components/staffs/ActionButton.vue'
import ReservationTable from '../components/staffs/ReservationTable.vue'
import { getReservations } from '../api/auth/reservation'
import { fetchRoom } from '../api/auth/roomApi'

export default {
  name: 'ReceptionistDashboard',
  components: { Header, MetricCard, ActionButton, ReservationTable },
  data() {
    return {
      reservations: [],
      rooms: [],
      searchQuery: '',
      currentTime: '',
      currentDate: '',
      activeReservationTab: 'arrivals',
      reservationTabs: [
        { id: 'arrivals', name: 'Arrivals', icon: 'flight_land', count: 0 },
        { id: 'departures', name: 'Departures', icon: 'flight_takeoff', count: 0 },
        { id: 'in-house', name: 'In-House', icon: 'hotel', count: 0 },
        { id: 'pending', name: 'Pending', icon: 'pending', count: 0 }
      ]
    }
  },
  computed: {
    metrics() {
      const today = new Date().toISOString().split('T')[0]
      
      const expectedArrivals = this.reservations.filter(r => 
        r.check_in === today && r.status === 'confirmed'
      ).length
      
      const expectedDepartures = this.reservations.filter(r => 
        r.check_out === today && r.status === 'checked-in'
      ).length
      
      const roomsOccupied = this.rooms.filter(r => r.status === 'occupied').length
      const roomsAvailable = this.rooms.filter(r => r.status === 'available').length
      const totalRooms = this.rooms.length
      const inHouseGuests = this.reservations.filter(r => r.status === 'checked-in').length
      const pendingCheckins = this.reservations.filter(r => r.status === 'confirmed').length
      const vipGuests = this.reservations.filter(r => r.vip).length
      
      // Calculate revenue (simplified)
      const revenueToday = this.reservations
        .filter(r => r.check_in === today || r.check_out === today)
        .reduce((sum, r) => sum + (r.total_price || 0), 0)

      return {
        expectedArrivals,
        expectedDepartures,
        roomsOccupied,
        roomsAvailable,
        totalRooms,
        inHouseGuests,
        pendingCheckins,
        vipGuests,
        revenueToday: revenueToday.toFixed(2),
        totalGuestsToday: expectedArrivals + inHouseGuests,
        averageStay: '2.3',
        walkIns: '3'
      }
    },
    
    filteredReservations() {
      let filtered = this.reservations
      
      // Filter by active tab
      const today = new Date().toISOString().split('T')[0]
      switch (this.activeReservationTab) {
        case 'arrivals':
          filtered = filtered.filter(r => r.check_in === today && r.status === 'confirmed')
          break
        case 'departures':
          filtered = filtered.filter(r => r.check_out === today && r.status === 'checked-in')
          break
        case 'in-house':
          filtered = filtered.filter(r => r.status === 'checked-in')
          break
        case 'pending':
          filtered = filtered.filter(r => r.status === 'pending')
          break
      }
      
      // Filter by search query
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase()
        filtered = filtered.filter(r =>
          (r.guest_name && r.guest_name.toLowerCase().includes(query)) ||
          (r.room_number && r.room_number.toLowerCase().includes(query)) ||
          (r.reservation_id && r.reservation_id.toLowerCase().includes(query))
        )
      }
      
      return filtered
    },
    
    occupancyRate() {
      if (this.metrics.totalRooms === 0) return 0
      return Math.round((this.metrics.roomsOccupied / this.metrics.totalRooms) * 100)
    },
    
    roomStatuses() {
      return [
        {
          type: 'available',
          label: 'Available',
          count: this.metrics.roomsAvailable,
          icon: 'check_circle',
          iconColor: 'text-green-600',
          textColor: 'text-green-700',
          borderColor: 'border-green-200'
        },
        {
          type: 'occupied',
          label: 'Occupied',
          count: this.metrics.roomsOccupied,
          icon: 'person',
          iconColor: 'text-red-600',
          textColor: 'text-red-700',
          borderColor: 'border-red-200'
        },
        {
          type: 'maintenance',
          label: 'Maintenance',
          count: this.rooms.filter(r => r.status === 'maintenance').length,
          icon: 'build',
          iconColor: 'text-yellow-600',
          textColor: 'text-yellow-700',
          borderColor: 'border-yellow-200'
        },
        {
          type: 'cleaning',
          label: 'Cleaning',
          count: this.rooms.filter(r => r.status === 'cleaning').length,
          icon: 'cleaning_services',
          iconColor: 'text-purple-600',
          textColor: 'text-purple-700',
          borderColor: 'border-purple-200'
        }
      ]
    },
    
    recentActivities() {
      return [
        {
          id: 1,
          message: 'John Smith checked into Room 101',
          time: '10:30 AM',
          icon: 'login',
          iconColor: 'text-green-500'
        },
        {
          id: 2,
          message: 'Room 205 marked for cleaning',
          time: '10:15 AM',
          icon: 'cleaning_services',
          iconColor: 'text-purple-500'
        },
        {
          id: 3,
          message: 'New reservation created for Sarah Wilson',
          time: '9:45 AM',
          icon: 'add',
          iconColor: 'text-blue-500'
        }
      ]
    },
    
    vipAlerts() {
      return [
        {
          id: 1,
          guestName: 'Mr. Robert Chen',
          message: 'VIP guest arriving at 2:00 PM. Prepare welcome amenities.',
          time: 'Arrival: Today, 2:00 PM'
        }
      ]
    },
    
    arrivalTimeRange() {
      return '2:00 PM - 4:00 PM'
    },
    
    departureTimeRange() {
      return '10:00 AM - 12:00 PM'
    }
  },
  async mounted() {
    await this.loadData()
    this.startClock()
  },
  beforeUnmount() {
    if (this.clockInterval) {
      clearInterval(this.clockInterval)
    }
  },
  methods: {
    async loadData() {
      try {
        const [resRes, resRooms] = await Promise.all([
          getReservations(),
          fetchRoom()
        ])
        
        this.reservations = resRes || []
        this.rooms = resRooms?.result || []
        
        // Update tab counts
        this.updateTabCounts()
      } catch (err) {
        console.error('Error loading data:', err)
      }
    },
    
    updateTabCounts() {
      const today = new Date().toISOString().split('T')[0]
      
      this.reservationTabs = this.reservationTabs.map(tab => {
        let count = 0
        switch (tab.id) {
          case 'arrivals':
            count = this.reservations.filter(r => r.check_in === today && r.status === 'confirmed').length
            break
          case 'departures':
            count = this.reservations.filter(r => r.check_out === today && r.status === 'checked-in').length
            break
          case 'in-house':
            count = this.reservations.filter(r => r.status === 'checked-in').length
            break
          case 'pending':
            count = this.reservations.filter(r => r.status === 'pending').length
            break
        }
        return { ...tab, count }
      })
    },
    
    startClock() {
      this.updateTime()
      this.clockInterval = setInterval(() => {
        this.updateTime()
      }, 60000) // Update every minute
    },
    
    updateTime() {
      const now = new Date()
      this.currentTime = now.toLocaleTimeString('en-US', { 
        hour: '2-digit', 
        minute: '2-digit',
        hour12: true 
      })
      this.currentDate = now.toLocaleDateString('en-US', { 
        weekday: 'long', 
        year: 'numeric', 
        month: 'long', 
        day: 'numeric' 
      })
    },
    
    tabBadgeClasses(count) {
      return count > 0 
        ? 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-primary text-white'
        : 'inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600'
    },
    
    handleSearch(query) {
      this.searchQuery = query
    },
    
    handleNewReservation() {
      this.$router.push('/reservations/new')
    },
    
    handleCheckIn() {
      this.activeReservationTab = 'arrivals'
    },
    
    handleCheckOut() {
      this.activeReservationTab = 'departures'
    },
    
    handleViewCalendar() {
      this.$router.push('/calendar')
    },
    
    handleRoomStatus() {
      this.$router.push('/rooms')
    },
    
    handleGuestSearch() {
      this.searchQuery = ''
      // Focus search input
      setTimeout(() => {
        const searchInput = document.querySelector('input[type="text"]')
        if (searchInput) searchInput.focus()
      }, 100)
    },
    
    checkInGuest(reservation) {
      reservation.status = 'checked-in'
      // API call to update status
      this.updateTabCounts()
    },
    
    checkOutGuest(reservation) {
      reservation.status = 'checked-out'
      // API call to update status
      this.updateTabCounts()
    },
    
    viewReservation(reservation) {
      this.$router.push(`/reservations/${reservation.id}`)
    },
    
    editReservation(reservation) {
      this.$router.push(`/reservations/edit/${reservation.id}`)
    },
    
    cancelReservation(reservation) {
      if (confirm(`Are you sure you want to cancel reservation for ${reservation.guest_name}?`)) {
        reservation.status = 'cancelled'
        // API call to cancel reservation
        this.updateTabCounts()
      }
    }
  }
}
</script>

<style scoped>
/* Custom styles for the dashboard */
</style>