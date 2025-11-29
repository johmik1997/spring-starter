<template>
  <div v-if="show" class="fixed inset-0 z-50 overflow-y-auto">
    <div
      class="flex items-center justify-center min-h-screen px-4 pt-4 pb-20 text-center sm:block sm:p-0"
    >
      <!-- Overlay -->
      <div
        class="fixed inset-0 bg-gray-500 bg-opacity-75 transition-opacity"
        @click="$emit('close')"
      ></div>

      <!-- Modal -->
      <div
        class="relative inline-block w-full max-w-3xl px-4 pt-5 pb-4 overflow-hidden text-left align-bottom transition-all transform bg-white rounded-lg shadow-xl sm:my-8 sm:align-middle sm:p-6"
      >
        <!-- Header -->
        <div class="flex items-center justify-between mb-6">
          <h3 class="text-xl font-semibold text-gray-900">Add New Guest</h3>
          <button
            @click="$emit('close')"
            class="text-gray-400 hover:text-gray-600 transition-colors duration-200"
          >
            <span class="material-icons-outlined">close</span>
          </button>
        </div>

        <!-- Error Message -->
        <div
          v-if="errorMessage"
          class="mb-4 p-4 bg-red-50 border border-red-200 rounded-lg"
        >
          <div class="flex items-center">
            <span class="material-icons-outlined text-red-500 mr-2">error</span>
            <p class="text-red-700 text-sm">{{ errorMessage }}</p>
          </div>
        </div>

        <!-- Success Message -->
        <div
          v-if="successMessage"
          class="mb-4 p-4 bg-green-50 border border-green-200 rounded-lg"
        >
          <div class="flex items-center">
            <span class="material-icons-outlined text-green-500 mr-2">check_circle</span>
            <p class="text-green-700 text-sm">{{ successMessage }}</p>
          </div>
        </div>

        <!-- FORM -->
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <!-- Personal Information -->
          <div class="bg-gray-50 p-6 rounded-lg border border-gray-200">
            <h4 class="text-lg font-medium text-gray-900 mb-4">
              Personal Information
            </h4>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-4 md:gap-6">
              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >First Name *</label
                >
                <input
                  v-model="form.first_name"
                  type="text"
                  required
                  class="form-input"
                  placeholder="Enter first name"
                />
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Last Name *</label
                >
                <input
                  v-model="form.last_name"
                  type="text"
                  required
                  class="form-input"
                  placeholder="Enter last name"
                />
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Username *</label
                >
                <input
                  v-model="form.username"
                  type="text"
                  required
                  class="form-input"
                  placeholder="Enter username"
                />
                <p class="text-xs text-gray-500 mt-1">
                  Will be auto-generated from name
                </p>
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Email Address *</label
                >
                <input
                  v-model="form.email"
                  type="email"
                  required
                  class="form-input"
                  placeholder="Enter email address"
                />
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Phone Number *</label
                >
                <input
                  v-model="form.phone"
                  type="tel"
                  required
                  class="form-input"
                  placeholder="+251911234567"
                />
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Temporary Password *</label
                >
                <input
                  v-model="form.password"
                  type="text"
                  required
                  class="form-input"
                  placeholder="Enter temporary password"
                />
                <p class="text-xs text-gray-500 mt-1">
                  Guest will change this on first login
                </p>
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Date of Birth</label
                >
                <input
                  v-model="form.date_of_birth"
                  type="date"
                  class="form-input"
                />
              </div>

              <div>
                <label class="block mb-2 text-sm font-medium text-gray-700"
                  >Address</label
                >
                <input
                  v-model="form.address"
                  type="text"
                  class="form-input"
                  placeholder="Addis Ababa, Ethiopia"
                />
              </div>
            </div>
          </div>

          <!-- Special Requests -->
          <div class="bg-gray-50 p-6 rounded-lg border border-gray-200">
            <h4 class="text-lg font-medium text-gray-900 mb-4">
              Special Requests
            </h4>
            <div>
              <label class="block mb-2 text-sm font-medium text-gray-700"
                >Additional Notes & Requests</label
              >
              <textarea
                v-model="form.notes"
                rows="4"
                class="form-input w-full resize-none"
                placeholder="Enter any special requests, preferences, or notes about the guest..."
              ></textarea>
            </div>
          </div>

          <!-- Actions -->
          <div class="flex justify-end space-x-3 pt-6 border-t border-gray-200">
            <button
              @click="$emit('close')"
              type="button"
              class="cancel-button"
            >
              Cancel
            </button>

            <button
              type="submit"
              :disabled="!isFormValid || isLoading"
              class="submit-button"
            >
              <span v-if="isLoading" class="flex items-center">
                <svg class="spinner" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                  <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                  <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
                Adding...
              </span>
              <span v-else>Add Guest</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script>
import { registerUser } from "../../api/auth/loginApi";

export default {
  name: "AddGuestModal",

  props: {
    show: Boolean,
  },

  data() {
    return {
      isLoading: false,
      errorMessage: "",
      successMessage: "",

      form: {
        username: "",
        email: "",
        password: "TempPass123!",
        first_name: "",
        last_name: "",
        phone: "",
        address: "Addis Ababa, Ethiopia",
        date_of_birth: "",
        role_id: 2,
        temp_password_flag: true,
        status: "Active",
        notes: "",
      },
    };
  },

  computed: {
    isFormValid() {
      return (
        this.form.username.trim() &&
        this.form.email.trim() &&
        this.form.password.trim() &&
        this.form.first_name.trim() &&
        this.form.last_name.trim() &&
        this.form.phone.trim()
      );
    },
  },

  methods: {
    async handleSubmit() {
      if (!this.isFormValid || this.isLoading) return;

      this.isLoading = true;
      this.errorMessage = "";
      this.successMessage = "";

      try {
        const payload = { ...this.form };
        console.log("Submitting guest data:", payload);

        const response = await registerUser(payload);
        console.log("Guest added successfully:", response);

        this.successMessage = "Guest added successfully!";

        setTimeout(() => {
          this.$emit("save", response);
          this.$emit("close");
        }, 1200);
      } catch (error) {
        console.error("Error adding guest:", error);
        
        if (error.response) {
          const { status, data } = error.response;
          
          if (status === 400) {
            if (typeof data === 'object') {
              const errors = [];
              for (const [field, messages] of Object.entries(data)) {
                if (Array.isArray(messages)) {
                  errors.push(`${field}: ${messages.join(', ')}`);
                } else {
                  errors.push(`${field}: ${messages}`);
                }
              }
              this.errorMessage = `Please check the form: ${errors.join('; ')}`;
            } else {
              this.errorMessage = data || 'Validation error occurred';
            }
          } else if (status === 409) {
            this.errorMessage = "A user with this username or email already exists.";
          } else if (status === 500) {
            this.errorMessage = "Server error. Please try again later.";
          } else {
            this.errorMessage = `Error ${status}: ${data?.detail || 'Unable to add guest'}`;
          }
        } else if (error.request) {
          this.errorMessage = "Network error. Please check your connection and try again.";
        } else {
          this.errorMessage = error.message || "An unexpected error occurred. Please try again.";
        }
      } finally {
        this.isLoading = false;
      }
    },

    generateUsername() {
      if (this.form.first_name && this.form.last_name) {
        const firstName = this.form.first_name.toLowerCase().replace(/\s+/g, '');
        const lastName = this.form.last_name.toLowerCase().replace(/\s+/g, '');
        this.form.username = `${firstName}.${lastName}`;

        if (this.form.password === "TempPass123!") {
          const randomNum = Math.floor(1000 + Math.random() * 9000);
          this.form.password = `Temp${randomNum}!`;
        }
      }
    },

    resetForm() {
      this.form = {
        username: "",
        email: "",
        password: "TempPass123!",
        first_name: "",
        last_name: "",
        phone: "",
        address: "Addis Ababa, Ethiopia",
        date_of_birth: "",
        role_id: 2,
        temp_password_flag: true,
        status: "Active",
        notes: "",
      };

      this.errorMessage = "";
      this.successMessage = "";
      this.isLoading = false;
    },
  },

  watch: {
    show(value) {
      if (!value) this.resetForm();
    },
    "form.first_name": function () {
      this.generateUsername();
    },
    "form.last_name": function () {
      this.generateUsername();
    },
  },
};
</script>

<style scoped>
@import url("https://fonts.googleapis.com/icon?family=Material+Icons+Outlined");

.material-icons-outlined {
  font-size: 20px;
  width: 20px;
  height: 20px;
}

/* Form Input Styles */
.form-input {
  width: 100%;
  padding: 0.5rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 0.5rem;
  background-color: white;
  color: #111827;
  font-size: 0.875rem;
  transition: all 0.2s ease-in-out;
}

.form-input:focus {
  outline: none;
  border-color: #0f766e;
  box-shadow: 0 0 0 2px rgba(15, 118, 110, 0.1);
}

.form-input::placeholder {
  color: #6b7280;
}

/* Button Styles */
.submit-button {
  padding: 0.5rem 1.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: white;
  background-color: #0f766e;
  border-radius: 0.5rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease-in-out;
}

.submit-button:hover:not(:disabled) {
  background-color: #115e59;
}

.submit-button:focus {
  outline: none;
  box-shadow: 0 0 0 2px rgba(15, 118, 110, 0.2);
}

.submit-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.cancel-button {
  padding: 0.5rem 1.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  color: #374151;
  background-color: white;
  border: 1px solid #d1d5db;
  border-radius: 0.5rem;
  cursor: pointer;
  transition: all 0.2s ease-in-out;
}

.cancel-button:hover {
  background-color: #f9fafb;
}

.cancel-button:focus {
  outline: none;
  box-shadow: 0 0 0 2px rgba(156, 163, 175, 0.2);
}

/* Spinner Animation */
.spinner {
  animation: spin 1s linear infinite;
  width: 1rem;
  height: 1rem;
  margin-right: 0.5rem;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .form-input {
    padding: 0.75rem;
    font-size: 1rem;
  }
  
  .submit-button,
  .cancel-button {
    padding: 0.75rem 1.5rem;
    font-size: 1rem;
  }
}
</style>