package me.rorschach.coscore.classes;

import org.bukkit.permissions.Permission;

public class JoinData {
    public Permission perm;
    public String message;

    public JoinData(Permission p, String m) {
        perm = p;
        message = m;
    }

}
