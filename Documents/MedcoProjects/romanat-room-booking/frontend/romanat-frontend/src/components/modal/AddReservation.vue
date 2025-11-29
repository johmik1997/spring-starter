<template>
  <transition name="fade">
    <div
      v-if="show"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
    >
      <div
        class="bg-white rounded-xl shadow-lg w-full max-w-4xl p-6 relative max-h-[95vh] h-[85vh] overflow-y-auto">
        <div class="flex justify-between items-center mb-4">
          <h2 class="text-lg font-bold text-gray-900">Add New Reservation</h2>
          <button @click="close" class="text-gray-500 hover:text-gray-700">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>

        <div class="p-6 overflow-y-auto max-h-[60vh]">
          <form @submit.prevent="saveReservation" class="space-y-6 text-black">
            <!-- Customer Selection -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Customer *</label>
              <select 
                v-model="form.customer_id"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-[#0f766e]/40"
              >
                <option value="">Select a customer</option>
                <option v-for="customer in customers" :key="customer.id" :value="customer.id">
                  {{ customer.name }} - {{ customer.email }}
                </option>
              </select>
            </div>

            <!-- Room Selection -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Room *</label>
              <select 
                v-model="form.room_id"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              >
                <option value="">Select a room</option>
                <option 
                  v-for="room in availableRooms" 
                  :key="room.id" 
                  :value="room.id"
                >
                  {{ room.room_number }} - {{ room.room_type }} (${{ room.price_per_night }}/night)
                </option>
              </select>
            </div>

            <!-- Dates -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Check-in Date *</label>
                <input 
                  v-model="form.check_in"
                  type="date" 
                  required
                  :min="minDate"
                  @change="updateAvailableRooms"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
                />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">Check-out Date *</label>
                <input 
                  v-model="form.check_out"
                  type="date" 
                  required
                  :min="form.check_in || minDate"
                  @change="updateAvailableRooms"
                  class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
                />
              </div>
            </div>

            <!-- Number of Guests -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Number of Guests *</label>
              <input 
                v-model="form.number_of_guests"
                type="number" 
                min="1"
                max="10"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              />
            </div>

            <!-- Status -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Status *</label>
              <select 
                v-model="form.status"
                required
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500"
              >
                <option value="pending">Pending</option>
                <option value="confirmed">Confirmed</option>
                <option value="checked_in">Checked In</option>
                <option value="checked_out">Checked Out</option>
                <option value="cancelled">Cancelled</option>
              </select>
            </div>

            <!-- Total Price (Readonly) -->
            <div v-if="showTotalPrice" class="bg-gray-50 p-4 rounded-lg">
              <label class="block text-sm font-medium text-gray-700 mb-2">Total Price</label>
              <div class="flex items-center justify-between">
                <span class="text-2xl font-bold text-gray-900">${{ calculatedTotalPrice }}</span>
                <span class="text-sm text-gray-500">{{ totalNights }} night(s)</span>
              </div>
              <div class="mt-2 text-sm text-gray-600">
                <div class="flex justify-between">
                  <span>Room rate:</span>
                  <span>${{ selectedRoom?.price_per_night }}/night</span>
                </div>
                <div class="flex justify-between">
                  <span>Taxes & fees:</span>
                  <span>${{ taxesAndFees }}</span>
                </div>
              </div>
            </div>

            <!-- Special Requests -->
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">Special Requests</label>
              <textarea 
                v-model="form.special_requests"
                rows="3"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-blue-500/20 focus:border-[#0f766e]/500"
                placeholder="Any special requests or notes..."
              ></textarea>
            </div>
          </form>
        </div>

        <!-- Footer -->
        <div class="flex justify-end gap-3 p-6 border-t border-gray-200 bg-gray-50">
          <button 
            @click="close"
            type="button"
            class="px-6 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
          >
            Cancel
          </button>
          <button 
            @click="saveReservation"
            :disabled="!isFormValid"
            class="px-6 py-2 text-sm font-medium text-white bg-[#0f766e] border border-transparent rounded-lg hover:bg-[#0f766e]/60 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
          >
            Create Reservation
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script>
import { fetchCustomers } from '../../api/auth/loginApi'
import { fetchRoom} from '../../api/auth/roomApi'

export default {
  name: 'AddReservationModal',
  props: {
    show: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      form: {
        customer_id: "",
        room_id: "",
        check_in: "",
        check_out: "",
        number_of_guests: 1,
        status: "pending",
        special_requests: ""
      },
      customers: [],
      availableRooms: [],
      allRooms: []
    }
  },
  computed: {
    minDate() {
      return new Date().toISOString().split('T')[0]
    },
    
    totalNights() {
      if (!this.form.check_in || !this.form.check_out) return 0
      const checkIn = new Date(this.form.check_in)
      const checkOut = new Date(this.form.check_out)
      const diffTime = Math.abs(checkOut - checkIn)
      return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    },
    
    selectedRoom() {
      if (!this.form.room_id) return null
      return this.availableRooms.find(room => room.id === this.form.room_id)
    },
    
    calculatedTotalPrice() {
      if (!this.selectedRoom || this.totalNights === 0) return '0.00'
      console.log(this.selectedRoom);
      
      const roomTotal = Number(this.selectedRoom.price) * this.totalNights
      console.log(roomTotal);
      
      const total = roomTotal + parseFloat(this.taxesAndFees)

      console.log(total.toFixed(2));
      console.log(total);
      
      return total.toFixed(2)
    },
    
    taxesAndFees() {
      if (!this.selectedRoom || this.totalNights === 0) return '0.00'
      const roomTotal = this.selectedRoom.price * this.totalNights
      return (roomTotal * 0.15).toFixed(2) // 15% taxes and fees
    },
    
    showTotalPrice() {
      return this.form.room_id && this.form.check_in && this.form.check_out
    },
    
    isFormValid() {
      return (
        this.form.customer_id &&
        this.form.room_id &&
        this.form.check_in &&
        this.form.check_out &&
        this.form.number_of_guests &&
        this.form.status
      )
    }
  },
  watch: {
    show(newVal) {
      if (newVal) {
        this.setDefaultDates()
        this.loadCustomers()
        this.loadAllRooms()
      } else {
        this.resetForm()
      }
    }
  },
  methods: {
    async loadCustomers() {
      try {
        const response = await fetchCustomers()
        this.customers = response.result || response
      } catch (error) {
        console.error('Error loading customers:', error)
        // Fallback sample data
        this.customers = [
          { id: 1, name: 'John Smith', email: 'john@email.com' },
          { id: 2, name: 'Sarah Johnson', email: 'sarah@email.com' }
        ]
      }
    },
    
    async loadAllRooms() {
      try {
        const response = await fetchRoom()
        this.allRooms = response.result || response
        this.updateAvailableRooms()
      } catch (error) {
        console.error('Error loading rooms:', error)
        // Fallback sample data
        this.allRooms = [
          { id: 1, room_number: '101', room_type: 'Standard Queen', price_per_night: 100, status: 'available' },
          { id: 2, room_number: '201', room_type: 'Deluxe King', price_per_night: 150, status: 'available' }
        ]
        this.updateAvailableRooms()
      }
    },
    
    updateAvailableRooms() {
      if (!this.form.check_in || !this.form.check_out) {
        this.availableRooms = this.allRooms.filter(room => room.status === 'available')
      } else {
        // In a real app, you would call an API to get available rooms for the date range
        this.availableRooms = this.allRooms.filter(room => room.status === 'available')
      }
    },
    
    setDefaultDates() {
      // Set default check-in to tomorrow
      const tomorrow = new Date()
      tomorrow.setDate(tomorrow.getDate() + 1)
      this.form.check_in = tomorrow.toISOString().split('T')[0]
      
      // Set default check-out to day after tomorrow
      const dayAfter = new Date(tomorrow)
      dayAfter.setDate(dayAfter.getDate() + 2)
      this.form.check_out = dayAfter.toISOString().split('T')[0]
    },
    
    close() {
      this.$emit('close')
    },
    
    async saveReservation() {
      if (!this.isFormValid) {
        alert('Please fill in all required fields.')
        return
      }

      try {
        // Find selected customer and room
        const customer = this.customers.find(c => c.id === parseInt(this.form.customer_id))
        const room = this.availableRooms.find(r => r.id === parseInt(this.form.room_id))
        
        // Prepare reservation data
        const reservationData = {
          customer_id: this.form.customer_id,
          room_id: this.form.room_id,
          check_in: this.form.check_in,
          check_out: this.form.check_out,
          number_of_guests: parseInt(this.form.number_of_guests),
          status: this.form.status,
          special_requests: this.form.special_requests,
          total_amount: this.calculatedTotalPrice
        }
        
        // Emit the reservation data
        this.$emit('save', reservationData)
        this.resetForm()
        
      } catch (error) {
        console.error('Error saving reservation:', error)
        alert('Failed to create reservation. Please try again.')
      }
    },
    
    resetForm() {
      this.form = {
        customer_id: "",
        room_id: "",
        check_in: "",
        check_out: "",
        number_of_guests: 1,
        status: "pending",
        special_requests: ""
      }
      this.availableRooms = []
    }
  }
}
</script>

<style scoped>
.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

.material-symbols-outlined {
  font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
}
</style>