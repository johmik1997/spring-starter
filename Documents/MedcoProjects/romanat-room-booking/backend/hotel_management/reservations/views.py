from rest_framework import viewsets, permissions, status
from rest_framework.views import APIView
from rest_framework.response import Response
from rest_framework.decorators import action
from django.utils import timezone
from accounts.permissions import RoleBasedPermission
from reservations.models import Reservation
from reservations.serializers import ReservationSerializer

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

        reservation.status = 'Cancelled'
        reservation.cancelled_at = timezone.now()
        reservation.save()
        return Response({"status": "Reservation cancelled"}, status=status.HTTP_200_OK)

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

        reservation.status = new_status
        reservation.save(update_fields=["status"])

        return Response({
            "message": "Reservation status updated successfully",
            "reservation_id": reservation.id,
            "status": new_status
        }, status=200)
