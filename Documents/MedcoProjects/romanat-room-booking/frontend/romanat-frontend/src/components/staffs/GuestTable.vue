<template>
  <div class="mt-6 flow-root">
    <div class="-mx-4 -my-2 overflow-x-auto sm:-mx-6 lg:-mx-8">
      <div class="inline-block min-w-full py-2 align-middle sm:px-6 lg:px-8">
        <div class="overflow-hidden shadow-sm rounded-xl">
          <table class="min-w-full">
            <thead class="bg-gray-50">
              <tr>
                <th v-for="column in columns" :key="column.key" class="py-3.5 pl-4 pr-3 text-left text-sm font-semibold text-gray-900 sm:pl-6">
                  {{ column.label }}
                </th>
                <th class="relative py-3.5 pl-3 pr-4 sm:pr-6">Actions</th>
              </tr>
            </thead>

            <tbody class="bg-white">
              <tr v-for="guest in guests" :key="guest.id" class="hover:bg-gray-50">
                
                <!-- NAME -->
                <td class="whitespace-nowrap px-3 py-4 text-sm text-gray-900">
                  {{ guest.first_name }} {{ guest.last_name }}
                </td>

                <!-- EMAIL -->
                <td class="whitespace-nowrap px-3 py-4 text-sm text-gray-500">
                  {{ guest.email }}
                </td>

                <!-- PHONE -->
                <td class="whitespace-nowrap px-3 py-4 text-sm text-gray-500">
                  {{ guest.phone || 'N/A' }}
                </td>

                <!-- ROLE -->
                <td class="whitespace-nowrap px-3 py-4 text-sm text-gray-500">
                  {{ guest.role?.name || 'N/A' }}
                </td>

                <!-- REGISTERED BY -->
                <td class="whitespace-nowrap px-3 py-4 text-sm text-gray-500">
                  {{ guest.registered_by || 'N/A' }}
                </td>

                <!-- STATUS -->
                <td class="whitespace-nowrap px-3 py-4 text-sm">
                  <span :class="statusClasses(guest.status?.toLowerCase())">
                    {{ guest.status || 'Active' }}
                  </span>
                </td>

                <!-- ACTIONS -->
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

              </tr>
            </tbody>

          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'GuestTable',
  props: {
    guests: {
      type: Array,
      required: true
    },
    columns: {
      type: Array,
      default: () => [
        { key: 'name', label: 'Guest Name' },
        { key: 'email', label: 'Email' },
        { key: 'phone', label: 'Phone' },
        { key: 'role', label: 'Role' },
        { key: 'registered_by', label: 'Registered By' },
        { key: 'status', label: 'Status' }
      ]
    }
  },
  emits: ['view-guest', 'edit-guest'],
  methods: {
    statusClasses(status) {
      const statusMap = {
        'checked-in': 'inline-flex items-center rounded-md bg-green-50 px-2 py-1 text-xs font-medium text-green-700 ring-1 ring-inset ring-green-600/20',
        'checked-out': 'inline-flex items-center rounded-md bg-gray-50 px-2 py-1 text-xs font-medium text-gray-600 ring-1 ring-inset ring-gray-500/10',
        'cancelled': 'inline-flex items-center rounded-md bg-red-50 px-2 py-1 text-xs font-medium text-red-700 ring-1 ring-inset ring-red-600/10'
      }
      return statusMap[status] || statusMap['checked-out']
    }
  }
}
</script>
