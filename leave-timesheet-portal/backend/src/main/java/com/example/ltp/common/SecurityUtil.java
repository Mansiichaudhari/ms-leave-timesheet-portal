package com.example.ltp.common;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {
  private SecurityUtil() {}
  public static String username() {
    Authentication a = SecurityContextHolder.getContext().getAuthentication();
    return a == null ? "unknown" : a.getName();
  }
}
