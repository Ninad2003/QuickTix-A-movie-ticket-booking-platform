package com.quicktix.theatreops.showseat.exception;

public class SeatNotLockedException extends RuntimeException {
    private static final long serialVersionUID = 2761975041940162729L;

	public SeatNotLockedException(String message) {
        super(message);
    }
}
