from rest_framework import viewsets, permissions, status
from rest_framework.response import Response
from rest_framework.decorators import action

from .models import Review, RoomType, Room
from .serializers import ReviewSerializer, RoomTypeSerializer, RoomSerializer
from accounts.permissions import RoleBasedPermission


class RoomTypeViewSet(viewsets.ModelViewSet):
    queryset = RoomType.objects.all()
    serializer_class = RoomTypeSerializer

    def get_permissions(self):
        if self.action in ["list", "retrieve"]:
            return [permissions.AllowAny()]
        self.required_permission = "manage_rooms"
        return [RoleBasedPermission()]


class RoomViewSet(viewsets.ModelViewSet):
    queryset = Room.objects.all()
    serializer_class = RoomSerializer

    def get_permissions(self):
        if self.action in ["list", "retrieve"]:
            return [permissions.AllowAny()]
        self.required_permission = "manage_rooms"
        return [RoleBasedPermission()]

    @action(detail=True, methods=["post"], url_path="mark-unavailable")
    def mark_unavailable(self, request, pk=None):
        self.required_permission = "manage_rooms"

        for perm in self.get_permissions():
            perm.has_permission(request, self)

        room = self.get_object()
        room.status = "maintenance"
        room.save()

        return Response(
            {"status": f"Room {room.room_number} marked unavailable"},
            status=status.HTTP_200_OK,
        )
    @action(detail=True, methods=["get"], url_path="reviews")
    def get_reviews(self, request, pk=None):
        room = self.get_object()
        serializer = ReviewSerializer(room.reviews.all(), many=True)
        return Response(serializer.data)

    @action(detail=True, methods=["post"], url_path="add-review")
    def add_review(self, request, pk=None):
        room = self.get_object()

        data = request.data.copy()
        data["room"] = room.id

        serializer = ReviewSerializer(data=data)
        if serializer.is_valid():
            serializer.save()
            return Response(serializer.data, status=201)

        return Response(serializer.errors, status=400)


class ReviewViewSet(viewsets.ModelViewSet):
    queryset = Review.objects.all()
    serializer_class = ReviewSerializer

    def get_permissions(self):
        if self.action in ["list", "retrieve"]:
            return [permissions.AllowAny()]  # Anyone can view reviews
        self.required_permission = "manage_rooms"
        return [RoleBasedPermission()]