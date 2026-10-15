
package com.qaryati.qaryati.exception;

public class VillageNotFoundException extends RuntimeException {

    public VillageNotFoundException(Long villageId) {
        super("Village not found: " + villageId);
    }
}
