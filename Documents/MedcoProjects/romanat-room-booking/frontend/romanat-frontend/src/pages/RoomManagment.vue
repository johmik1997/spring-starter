<template>
  <div class="p-8">
    <!-- Page Header -->
    <PageHeader 
      title="Room Management"
      subtitle="Manage room status, availability, and assignments."
      action-text="Add New Room"
      @add-guest="openModal"
    />

    <!-- Room Statistics -->
    <RoomStats :stats="roomStats" />

    <!-- Search and Filters -->
    <RoomFilters 
      @search="handleSearch"
      @filter-change="handleFilterChange"
      @export-rooms="handleExportRooms"
      @refresh-rooms="handleRefreshRooms"
    />

    <!-- Loading State -->
    <div v-if="loading" class="text-center py-12">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-primary mx-auto"></div>
      <p class="mt-4 text-gray-600">Loading rooms...</p>
    </div>

    <!-- Table -->
    <div v-else class="mt-6 bg-white rounded-xl border border-gray-200 overflow-hidden shadow-sm">
      <table class="min-w-full bg-white rounded-xl overflow-hidden">
        <thead class="bg-gray-50">
          <tr>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Image</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Room</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Type</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Floor</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Price</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Category</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Size & View</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Capacity</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Status</th>
            <th class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">Actions</th>
          </tr>
        </thead>
        <tbody class="bg-white">
          <tr v-for="room in filteredRooms" 
          :key="room.id"
         class="hover:bg-gray-50 transition-colors duration-150 cursor-pointer"
         @click="goToRoomDetails(room.id)"
>
            <!-- Thumbnail -->
            <td class="px-6 py-4">
              <img 
                :src="room.thumbnail" 
                class="w-14 h-14 rounded-lg object-cover shadow-sm"
                alt="Room Image"
              />
            </td>

            <!-- Room Number -->
            <td class="px-6 py-4 font-medium text-gray-900">
              {{ room.room_number }}
            </td>

            <!-- Room Type -->
            <td class="px-6 py-4 text-gray-900">
              {{ room.room_type?.name || 'N/A' }}
            </td>

            <!-- Floor -->
            <td class="px-6 py-4 text-gray-900">
              {{ room.floor }}
            </td>

            <!-- Price -->
            <td class="px-6 py-4 text-gray-900">
              ${{ room.price }}
            </td>

            <!-- Category -->
            <td class="px-6 py-4 text-gray-900">
              <span :class="categoryBadgeClasses(room.category)">
                {{ room.category || 'Standard' }}
              </span>
            </td>

            <!-- Size -->
            <td class="px-6 py-4 text-gray-900">
              {{ room.size +" "+room.view || 'N/A' }} m²
            </td>
            <td class="px-6 py-4 text-gray-900">
              {{ room.capacity }} Guests
            </td>
            <td class="px-6 py-4">
              <span :class="statusBadgeClasses(room.status)">
                {{ formatStatus(room.status) }}
              </span>
            </td>
            <td class="px-6 py-4 text-sm font-medium">
                <td class="whitespace-nowrap py-4 pl-3 pr-4 text-right text-sm font-medium sm:pr-6">
                  <div class="flex items-center justify-end gap-2">
                    <button @click="$emit('edit-guest', guest)" class="p-1.5 text-gray-500 rounded hover:bg-gray-100">
                      <span class="material-symbols-outlined text-xl">edit</span>
                    </button>
                    <button @click="$emit('delete-guest', guest)" class="p-1.5 text-gray-500 rounded hover:bg-gray-100">
                      <span class="material-symbols-outlined text-xl">delete</span>
                    </button>
                  </div>
                </td>
            </td>
          </tr>
        </tbody>
      </table>

      <!-- Empty State -->
      <div v-if="filteredRooms.length === 0 && !loading" class="text-center py-12">
        <span class="material-symbols-outlined text-6xl text-gray-300 mb-4">meeting_room</span>
        <h3 class="text-lg font-medium text-gray-900 mb-2">No rooms found</h3>
        <p class="text-gray-500 mb-4">Try adjusting your search or filters</p>
        <button @click="resetFilters" class="bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary/90 transition-colors">
          Reset Filters
        </button>
      </div>
    </div>
    
    <AddRoomModal
      :isOpen="showAddRoomModal"
      @close="showAddRoomModal = false"
      @add-room="handleAddRoom"
    />
    
  </div>
</template>

<script>
import PageHeader from '../components/staffs/PageHeader.vue'
import RoomStats from '../components/staffs/RoomStats.vue'
import RoomFilters from '../components/staffs/RoomFilters.vue'
import AddRoomModal from '../components/modal/AddNewRoom.vue'
import { fetchRoom } from '../api/auth/roomApi'

export default {
  name: 'RoomManagementTable',
  components: { 
    PageHeader, 
    RoomStats, 
    RoomFilters, 
    AddRoomModal 
  },
  data() {
    return {
      showAddRoomModal: false,
      searchQuery: '',
      loading: false,
      filters: {
        status: 'all',
        type: 'all',
        floor: 'all',
        minPrice: '',
        maxPrice: ''
      },
      roomStats: {
        totalRooms: 0,
        availableRooms: 0,
        occupiedRooms: 0,
        occupancyRate: 0
      },
      rooms: []
    }
  },
  computed: {
    filteredRooms() {
      let filtered = this.rooms
      const query = this.searchQuery.toLowerCase()

      // Search
      if (query) {
        filtered = filtered.filter(r =>
          (r.room_number && r.room_number.toLowerCase().includes(query)) ||
          (r.room_type?.name && r.room_type.name.toLowerCase().includes(query)) ||
          (r.floor && r.floor.toString().includes(query)) ||
          (r.category && r.category.toLowerCase().includes(query)) ||
          (r.view && r.view.toLowerCase().includes(query)) ||
          (r.capacity && r.capacity.toString().includes(query))
        )
      }

      // Filters
      if (this.filters.status !== 'all') {
        filtered = filtered.filter(r => this.formatStatus(r.status) === this.filters.status)
      }
      if (this.filters.type !== 'all') {
        filtered = filtered.filter(r => r.room_type?.name === this.filters.type)
      }
      if (this.filters.floor !== 'all') {
        filtered = filtered.filter(r => r.floor === parseInt(this.filters.floor))
      }
      if (this.filters.minPrice) {
        filtered = filtered.filter(r => parseFloat(r.price) >= parseInt(this.filters.minPrice))
      }
      if (this.filters.maxPrice) {
        filtered = filtered.filter(r => parseFloat(r.price) <= parseInt(this.filters.maxPrice))
      }

      return filtered
    }
  },
  async mounted() {
    await this.loadRooms()
  },
  methods: {
    async loadRooms() {
      try {
        this.loading = true
        const response = await fetchRoom()
        
        // Handle the API response format
        if (response && response.result && Array.isArray(response.result)) {
          this.rooms = response.result
        } else {
          console.error('Unexpected API response format:', response)
          this.rooms = []
        }
        
        this.updateRoomStats()
      } catch (error) {
        console.error('Error loading rooms:', error)
        this.rooms = []
      } finally {
        this.loading = false
      }
    },

    openModal() {
      this.showAddRoomModal = true
    },

    async handleAddRoom(room) {
      try {
        // Here you would typically call your API to add the room
        // For now, we'll add it locally and refresh the list
        const newId = Math.max(...this.rooms.map(r => r.id)) + 1
        
        this.rooms.push({
          id: newId,
          room_number: room.room_number || room.number,
          room_type: { name: room.room_type || room.type },
          floor: parseInt(room.floor) || 1,
          price: parseFloat(room.price) || 0,
          status: 'available',
          thumbnail: room.thumbnail || '/api/placeholder/56/56',
          category: room.category || 'normal',
          size: room.size || '25',
          view: room.view || 'Standard View',
          capacity: room.capacity || '2',
          amenities: room.amenities || [],
          description: room.description || '',
          featured: room.featured || false,
          notes: room.notes || ''
        })

        this.updateRoomStats()
        console.log("New room added:", room)
        
        // Optionally refresh from API to get the actual data
        // await this.loadRooms()
      } catch (error) {
        console.error('Error adding room:', error)
      }
    },

    updateRoomStats() {
      const totalRooms = this.rooms.length
      const availableRooms = this.rooms.filter(r => r.status === "available").length
      const occupiedRooms = this.rooms.filter(r => r.status === "occupied").length
      const occupancyRate = totalRooms > 0 ? Math.round((occupiedRooms / totalRooms) * 100) : 0

      this.roomStats = {
        totalRooms,
        availableRooms,
        occupiedRooms,
        occupancyRate
      }
    },

    formatStatus(status) {
      const statusMap = {
        'available': 'Available',
        'occupied': 'Occupied',
        'reserved': 'Reserved',
        'maintenance': 'Maintenance',
        'cleaning': 'Cleaning'
      }
      return statusMap[status] || status
    },

    handleSearch(query) { 
      this.searchQuery = query 
    },
    
    handleFilterChange(filters) { 
      this.filters = { ...filters } 
    },
    
    handleExportRooms() { 
      console.log('Export rooms') 
    },
    
    async handleRefreshRooms() { 
      await this.loadRooms()
    },
    
    handleEditRoom(room) { 
      console.log('Edit room', room) 
    },
    
    async handleDeleteRoom(room) { 
      if (confirm(`Are you sure you want to delete room ${room.room_number}?`)) {
        try {
          // Here you would call your API to delete the room
          // For now, we'll remove it locally
          this.rooms = this.rooms.filter(r => r.id !== room.id)
          this.updateRoomStats()
          console.log('Room deleted:', room)
        } catch (error) {
          console.error('Error deleting room:', error)
        }
      }
    },
    
    // In your RoomManagementTable component
goToRoomDetails(id) {
      this.$router.push(`/staff/rooms/${id}`)
    },
    
    resetFilters() {
      this.searchQuery = ''
      this.filters = { 
        status: 'all', 
        type: 'all', 
        floor: 'all', 
        minPrice: '', 
        maxPrice: '' 
      }
    },
    
    statusBadgeClasses(status) {
      const formattedStatus = this.formatStatus(status)
      const classes = {
        'Available': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800',
        'Occupied': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800',
        'Reserved': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800',
        'Maintenance': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800',
        'Cleaning': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-purple-100 text-purple-800'
      }
      return classes[formattedStatus] || classes['Available']
    },

    categoryBadgeClasses(category) {
      const classes = {
        'normal': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800',
        'deluxe': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800',
        'suite': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-purple-100 text-purple-800',
        'executive': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800',
        'presidential': 'inline-flex px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800'
      }
      return classes[category] || classes['normal']
    }
  }
}
</script>

<style scoped>
</style>