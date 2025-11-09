package com.chatapp.controller.dto;

import java.util.List;

public class GroupDtos {
    public static class CreateGroupReq { public String nombre; public List<String> miembros; }
    public static class GroupRes { public Long id; public String nombre;public List<String> miembros;  }
}

