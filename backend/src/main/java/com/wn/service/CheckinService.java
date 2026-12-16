package com.wn.service;

import com.wn.utils.ResponseEntity;

public interface CheckinService {

    ResponseEntity checkin(Long userId);

    ResponseEntity getCheckinStatus(Long userId);
}
