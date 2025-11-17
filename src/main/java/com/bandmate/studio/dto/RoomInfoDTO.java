package com.bandmate.studio.dto;

public record RoomInfoDTO(
    Long roomSn,
    String roomName,
    Long studioSn,
    String studioName
) {}