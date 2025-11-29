<template>
  <transition name="fade">
<div
  v-if="isOpen"
  class="fixed inset-0 z-50 flex items-center justify-center bg-black/50"
>
  <div
    class="bg-white rounded-xl shadow-lg w-full max-w-5xl p-6 relative max-h-[95vh] h-[85vh] overflow-y-auto">
        <div class="flex justify-between items-center mb-4">
          <h2 class="text-lg font-bold text-gray-900">Add New Room</h2>
          <button @click="closeModal" class="text-gray-500 hover:text-gray-700">
            <span class="material-symbols-outlined">close</span>
          </button>
        </div>

        <form @submit.prevent="submitForm" class="flex flex-col gap-4">

          <!-- Room Number -->
             <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Room Number *</label>
            <input
              v-model="room.room_number"
              type="text"
              placeholder="e.g., 101"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 text-black focus:border-[#0f766e]"
              required
            />
          </div>

          <!-- Room Type -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Room Type *</label>
            <select
              v-model="room.room_type_id"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 text-black focus:border-[#0f766e]"
              required
            >
              <option value="" disabled>Select type</option>
              <option v-for="type in roomTypes" :key="type.id" :value="type.id">
                {{ type.name }}
              </option>
            </select>
          </div>
</div>

          <!-- Floor -->
             <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Floor *</label>
            <select
              v-model="room.floor"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 text-black focus:border-[#0f766e]"
              required
            >
              <option value="" disabled>Select floor</option>
              <option v-for="n in 10" :key="n" :value="n">{{ n }}</option>
            </select>
          </div>

          <!-- Price -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Price ($) *</label>
            <input
              v-model="room.price"
              type="number"
              min="0"
              step="0.01"
              placeholder="e.g., 120.00"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 text-black focus:border-[#0f766e]"
              required
            />
          </div>
</div>

  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <!-- Capacity -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Capacity *</label>
            <select
              v-model="room.capacity"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 text-black focus:border-[#0f766e]"
              required
            >
              <option value="" disabled>Select capacity</option>
              <option value="1">1 Guest</option>
              <option value="2">2 Guests</option>
              <option value="3">3 Guests</option>
              <option value="4">4 Guests</option>
            </select>
          </div>

          <!-- Category -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Category</label>
            <input
              v-model="room.category"
              type="text"
              placeholder="e.g., Luxury, Budget"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 text-black focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            />
          </div>
  </div>
    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <!-- Size -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Size (sq.m)</label>
            <input
              v-model="room.size"
              type="number"
              min="0"
              placeholder="e.g., 35"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 text-black focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            />
          </div>

          <!-- View -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">View</label>
            <input
              v-model="room.view"
              type="text"
              placeholder="e.g., Ocean, City"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 text-black focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            />
          </div>
    </div>
          <!-- Featured -->
          <div class="flex items-center gap-2">
            <input type="checkbox" v-model="room.featured" class="rounded border-gray-300  text-[#0f766e] focus:ring-[#0f766e]"/>
            <label class="text-gray-700 text-sm">Featured Room</label>
          </div>

          <!-- Status -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Status</label>
            <select v-model="room.status" class="w-full px-3 py-2 border border-gray-300 text-black rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]">
              <option value="">Select status</option>
              <option value="available">Available</option>
              <option value="maintenance">Maintenance</option>
              <option value="booked">Booked</option>
            </select>
          </div>

          <!-- Amenities -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Amenities</label>
            <div class="grid grid-cols-2 gap-2">
              <label v-for="amenity in availableAmenities" :key="amenity" class="flex items-center">
                <input type="checkbox" :value="amenity" v-model="room.amenities" class="rounded border-gray-300 text-[#0f766e] focus:ring-[#0f766e]"/>
                <span class="ml-2 text-sm text-gray-700">{{ amenity }}</span>
              </label>
            </div>
          </div>
               <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Title</label>
            <input
              v-model="room.title"
              type="text"
              placeholder="e.g., Ocean, City"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 text-black focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            />
          </div>  
           <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Subtitle</label>
            <input
              v-model="room.subtitle"
              type="text"
              placeholder="e.g., Ocean, City"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:ring-2 text-black focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            />
          </div>
          <!-- Description -->
          <div>
            <label class="block text-gray-700 text-sm font-medium mb-1">Description</label>
            <textarea
              v-model="room.description"
              placeholder="Room description..."
              rows="3"
              class="w-full px-3 py-2 border border-gray-300 text-black rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            ></textarea>
          </div>
<!-- Thumbnail Upload -->
<div>
  <label class="text-sm font-medium text-gray-700">Thumbnail</label>
  
  <div
    class="mt-2 w-40 h-40 border border-dashed border-gray-400 rounded-lg flex items-center justify-center cursor-pointer overflow-hidden bg-gray-50 hover:border-gray-600 transition"
    @click="thumbnailInput?.click()"
  >
    <!-- Preview -->
    <img
      v-if="thumbnailPreview"
      :src="thumbnailPreview"
      class="w-full h-full object-cover"
    />
    
    <!-- Placeholder -->
    <div v-else class="text-center text-gray-500 text-sm">
      Click to upload
    </div>
    
    <input
      type="file"
      accept="image/*"
      ref="thumbnailInput"
      @change="onThumbnailChange"
      class="hidden"
    />
  </div>
  
  <!-- Clear thumbnail button -->
  <button
    v-if="thumbnailPreview"
    type="button"
    @click="clearThumbnail"
    class="mt-2 text-sm text-red-600 hover:text-red-800"
  >
    Remove thumbnail
  </button>
</div>

<!-- Additional Images -->
<div class="mt-6">
  <label class="text-sm font-medium text-gray-700">Additional Images</label>
  
  <div class="mt-3 grid grid-cols-3 gap-4">
    <!-- Preview existing images -->
    <div
      v-for="(img, index) in imagesPreview"
      :key="index"
      class="relative w-32 h-32 border border-dashed border-gray-400 rounded-lg overflow-hidden bg-gray-50 group"
    >
      <img :src="img" class="w-full h-full object-cover" />
      <!-- Remove button -->
      <button
        type="button"
        @click="removeAdditionalImage(index)"
        class="absolute top-1 right-1 bg-red-500 text-white rounded-full w-6 h-6 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity"
      >
        ×
      </button>
    </div>
    
    <!-- + Upload Box -->
    <div
      class="w-32 h-32 border border-dashed border-gray-400 rounded-lg flex items-center justify-center cursor-pointer hover:border-gray-600 transition bg-gray-50 text-gray-500 text-3xl font-bold"
      @click="additionalInput?.click()"
    >
      +
      <input
        type="file"
        accept="image/*"
        ref="additionalInput"
        @change="onAdditionalImagesChange"
        multiple
        class="hidden"
      />
    </div>
  </div>
</div>


          <!-- Notes -->
           
            <div>
            <label class="block text-black text-sm font-medium mb-1">About a Room</label>
            <textarea
              v-model="room.about"
              placeholder="Optional notes..."
              rows="2"
              class="w-full px-3 py-2 border border-gray-300 text-black rounded-lg focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            ></textarea>
          </div>
          <div>
            <label class="block text-black text-sm font-medium mb-1">Notes</label>
            <textarea
              v-model="room.notes"
              placeholder="Optional notes..."
              rows="2"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg text-black focus:ring-2 focus:ring-[#0f766e]/20 focus:border-[#0f766e]"
            ></textarea>
          </div>

          <div class="flex justify-end gap-2 mt-4">
            <button type="button" @click="closeModal" class="px-4 py-2 rounded-lg bg-gray-200 hover:bg-gray-300 text-gray-700 transition-colors">
              Cancel
            </button>
            <button type="submit" class="px-4 py-2 rounded-lg bg-[#0f766e] text-white hover:bg-[#0f766e]/90 transition-colors">
              Add Room
            </button>
          </div>
        </form>
      </div>
    </div>
  </transition>
</template>
<script setup>
import { ref, defineProps, defineEmits, onMounted, nextTick } from 'vue';
import { createRoom, fetchRoomType } from '../../api/auth/roomApi';

const props = defineProps({ isOpen: Boolean });
const emits = defineEmits(['close', 'add-room']);

// Refs
const roomTypes = ref([]);
const thumbnailInput = ref(null);
const additionalInput = ref(null);

const availableAmenities = [
  'WiFi', 'TV', 'Air Conditioning', 'Mini Bar', 'Safe',
  'Balcony', 'Ocean View', 'Room Service'
];

// Image previews
const thumbnailPreview = ref(null);
const imagesPreview = ref([]);

// Room data
const room = ref({
  room_number: '',
  room_type_id: '',
  floor: '',
  price: '',
  capacity: '2',
  amenities: [],
  description: '',
  category: '',
  size: '',
  view: '',
  featured: false,
  status: '',
  notes: '',
  thumbnail_file: null,
  images_files: [],
  title: '',
  subtitle: '',
  about: ''
});

const closeModal = () => emits('close');

// =========================
// FIXED IMAGE HANDLERS
// =========================

// Thumbnail image upload
const onThumbnailChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    // Validate file type
    if (!file.type.startsWith('image/')) {
      alert('Please select an image file');
      return;
    }
    
    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      alert('File size must be less than 5MB');
      return;
    }
    
    thumbnailPreview.value = URL.createObjectURL(file);
    room.value.thumbnail_file = file;
  }
};

// Clear thumbnail
const clearThumbnail = () => {
  thumbnailPreview.value = null;
  room.value.thumbnail_file = null;
  if (thumbnailInput.value) {
    thumbnailInput.value.value = '';
  }
};

// Additional image upload
const onAdditionalImagesChange = (e) => {
  const files = Array.from(e.target.files);
  
  files.forEach(file => {
    // Validate file type
    if (!file.type.startsWith('image/')) {
      alert('Please select only image files');
      return;
    }
    
    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
      alert(`File ${file.name} is too large. Max size is 5MB`);
      return;
    }
    
    imagesPreview.value.push(URL.createObjectURL(file));
    room.value.images_files.push(file);
  });
  
  // Reset input to allow selecting same files again
  if (additionalInput.value) {
    additionalInput.value.value = '';
  }
};

// Remove additional image
const removeAdditionalImage = (index) => {
  imagesPreview.value.splice(index, 1);
  room.value.images_files.splice(index, 1);
};

// =========================
// FIXED FORM SUBMIT
// =========================
const submitForm = async () => {
  try {
    const formData = new FormData();
    
    // Append all basic fields
    Object.keys(room.value).forEach(key => {
      if (key === 'thumbnail_file') {
        if (room.value.thumbnail_file) {
          formData.append('thumbnail_file', room.value.thumbnail_file);
        }
      } 
      else if (key === 'images_files') {
        // Append each image file individually
        room.value.images_files.forEach(file => {
          formData.append('images_files', file);
        });
      }
      else if (key === 'amenities') {
        // Stringify arrays
        formData.append(key, JSON.stringify(room.value[key]));
      }
      else if (room.value[key] !== null && room.value[key] !== undefined) {
        formData.append(key, room.value[key]);
      }
    });
    
    // Debug: Log FormData contents
    console.log('Submitting form data:');
    for (let [key, value] of formData.entries()) {
      console.log(key, value);
    }
    
    const response = await createRoom(formData);
    emits('add-room', response);
    
    // Reset form
    resetForm();
    closeModal();
    
  } catch (error) {
    console.error('Error adding room:', error);
    alert('Failed to add room. Please try again.');
  }
};

// Reset form function
const resetForm = () => {
  // Clear image previews and URLs to prevent memory leaks
  if (thumbnailPreview.value) {
    URL.revokeObjectURL(thumbnailPreview.value);
  }
  imagesPreview.value.forEach(url => URL.revokeObjectURL(url));
  
  // Reset room data
  room.value = {
    room_number: '',
    room_type_id: '',
    floor: '',
    price: '',
    capacity: '2',
    amenities: [],
    description: '',
    category: '',
    size: '',
    view: '',
    featured: false,
    status: '',
    notes: '',
    thumbnail_file: null,
    images_files: [],
    title: '',
    subtitle: '',
    about: ''
  };
  
  thumbnailPreview.value = null;
  imagesPreview.value = [];
  
  // Reset file inputs
  if (thumbnailInput.value) thumbnailInput.value.value = '';
  if (additionalInput.value) additionalInput.value.value = '';
};

// Clean up URLs when component unmounts or modal closes
const cleanup = () => {
  if (thumbnailPreview.value) {
    URL.revokeObjectURL(thumbnailPreview.value);
  }
  imagesPreview.value.forEach(url => URL.revokeObjectURL(url));
};

// Fetch room types
onMounted(async () => {
  try {
    const response = await fetchRoomType();
    roomTypes.value = response.result;
  } catch (err) {
    console.error('Failed to fetch room types', err);
  }
});

// Cleanup when modal closes
defineExpose({ cleanup });
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from,
.fade-leave-to { opacity: 0; }
</style>
