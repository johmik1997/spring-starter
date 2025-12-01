from rest_framework import viewsets, permissions, status
from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework.decorators import action
from django.utils import timezone
from accounts.permissions import RoleBasedPermission
from reservations.models import Reservation
from reservations.serializers import ReservationSerializer
from django.db import transaction
# reservations/views.py (continued)
class ReservationViewSet(viewsets.ModelViewSet):
    """
    Manage reservations.
    Customers: can create and view their own reservations.
    Admin/Manager: can view all and manage reservations.
    """
    queryset = Reservation.objects.all()
    serializer_class = ReservationSerializer

    def get_permissions(self):
        if self.action in ['list', 'retrieve', 'create']:
            return [permissions.IsAuthenticated()]
        return [RoleBasedPermission(permission_name='manage_reservations')]

    def get_queryset(self):
        user = self.request.user
        if user.is_superuser or (user.role and user.role.name in ['Admin', 'Manager','Receptionist']):
            return Reservation.objects.all()
        return Reservation.objects.filter(customer=user)

    def perform_create(self, serializer):
        serializer.save(
            customer=self.request.user 
                if not (self.request.user.role and 
                        self.request.user.role.name in ['Admin', 'Manager', 'Receptionist'])
                else serializer.validated_data.get("customer"),
            
            created_by=self.request.user
        )

    def perform_update(self, serializer):
        serializer.save(updated_by=self.request.user)

    @action(detail=True, methods=['post'], url_path='cancel')
    def cancel_reservation(self, request, pk=None):
        reservation = self.get_object()
        user = request.user

        # Only owner or staff/admin can cancel
        if reservation.customer != user and not (user.is_superuser or (user.role and user.role.name in ['Admin', 'Manager'])):
            return Response({"detail": "Permission denied"}, status=status.HTTP_403_FORBIDDEN)

        if reservation.status == 'Cancelled':
            return Response({"detail": "Reservation is already cancelled"}, status=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            old_status = reservation.status
            reservation.status = 'cancelled'
            reservation.cancelled_at = timezone.now()
            reservation.save()
            
            # If cancelling a checked-in reservation, free the room
            if old_status == 'checked_in' and reservation.room.status == 'occupied':
                reservation.room.status = 'available'
                reservation.room.save(update_fields=['status'])
        
        return Response({
            "status": "Reservation cancelled",
            "room_status": reservation.room.status
        }, status=status.HTTP_200_OK)

    @action(detail=True, methods=['post'], url_path='check-in')
    def check_in(self, request, pk=None):
        reservation = self.get_object()
        user = request.user
        
        # Check permissions
        if not (user.is_superuser or (user.role and user.role.name in ['Admin', 'Manager', 'Receptionist'])):
            return Response({"detail": "Permission denied"}, status=status.HTTP_403_FORBIDDEN)

        if reservation.status == 'checked_in':
            return Response({"detail": "Reservation is already checked in"}, status=status.HTTP_400_BAD_REQUEST)

        if reservation.status != 'confirmed':
            return Response({"detail": "Only confirmed reservations can be checked in"}, status=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            reservation.status = 'checked_in'
            reservation.checked_in_at = timezone.now()
            reservation.save()
            
            # Update room status to occupied
            reservation.room.status = 'occupied'
            reservation.room.save(update_fields=['status'])
        
        return Response({
            "status": "Guest checked in successfully",
            "room_status": reservation.room.status
        }, status=status.HTTP_200_OK)

    @action(detail=True, methods=['post'], url_path='check-out')
    def check_out(self, request, pk=None):
        reservation = self.get_object()
        user = request.user
        
        # Check permissions
        if not (user.is_superuser or (user.role and user.role.name in ['Admin', 'Manager', 'Receptionist'])):
            return Response({"detail": "Permission denied"}, status=status.HTTP_403_FORBIDDEN)

        if reservation.status == 'checked_out':
            return Response({"detail": "Reservation is already checked out"}, status=status.HTTP_400_BAD_REQUEST)

        if reservation.status != 'checked_in':
            return Response({"detail": "Only checked-in reservations can be checked out"}, status=status.HTTP_400_BAD_REQUEST)

        with transaction.atomic():
            reservation.status = 'checked_out'
            reservation.checked_out_at = timezone.now()
            reservation.save()
            
            # Update room status to available
            if reservation.room.status == 'occupied':
                reservation.room.status = 'available'
                reservation.room.save(update_fields=['status'])
        
        return Response({
            "status": "Guest checked out successfully",
            "room_status": reservation.room.status
        }, status=status.HTTP_200_OK)

    @action(detail=True, methods=['post'], url_path='confirm')
    def confirm_reservation(self, request, pk=None):
        reservation = self.get_object()
        user = request.user
        if not (user.is_superuser or (user.role and user.role.name in ['Admin', 'Manager'])):
            return Response({"detail": "Permission denied"}, status=status.HTTP_403_FORBIDDEN)

        if reservation.status == 'Confirmed':
            return Response({"detail": "Reservation is already confirmed"}, status=status.HTTP_400_BAD_REQUEST)

        reservation.status = 'Confirmed'
        reservation.confirmed_at = timezone.now()
        reservation.save()
        return Response({"status": "Reservation confirmed"}, status=status.HTTP_200_OK)

class ReservationStatusUpdateView(APIView):
    def patch(self, request, pk):
        try:
            reservation = Reservation.objects.get(id=pk)
        except Reservation.DoesNotExist:
            return Response({"error": "Reservation not found"}, status=404)

        new_status = request.data.get("status")

        allowed_status = [
            "pending",
            "confirmed",
            "checked_in",
            "checked_out",
            "cancelled"
        ]

        if not new_status:
            return Response({"error": "Status field is required"}, status=400)

        if new_status not in allowed_status:
            return Response({"error": "Invalid status"}, status=400)

        # Get old status for room update logic
        old_status = reservation.status
        
        # Use transaction to ensure both updates succeed or fail together
        with transaction.atomic():
            # Update reservation status
            reservation.status = new_status
            
            # Set timestamps for certain status changes
            if new_status == 'checked_in':
                reservation.checked_in_at = timezone.now()
            elif new_status == 'checked_out':
                reservation.checked_out_at = timezone.now()
            elif new_status == 'cancelled':
                reservation.cancelled_at = timezone.now()
            
            reservation.save()
            
            # Update room status based on reservation status
            room = reservation.room
            
            if new_status == 'checked_in':
                room.status = 'occupied'
                room.save(update_fields=['status'])
            
            elif new_status == 'checked_out':
                if room.status == 'occupied':
                    room.status = 'available'
                    room.save(update_fields=['status'])
            
            elif new_status == 'cancelled':
                # If cancelling a checked-in reservation, free the room
                if old_status == 'checked_in' and room.status == 'occupied':
                    room.status = 'available'
                    room.save(update_fields=['status'])

        return Response({
            "message": "Reservation status updated successfully",
            "reservation_id": reservation.id,
            "status": new_status,
            "room_status": reservation.room.status
        }, status=200)