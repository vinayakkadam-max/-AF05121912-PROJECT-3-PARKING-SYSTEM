package com.parkease.model;

import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Model class representing a parking booking record.
 */
public class Booking {
    private int           bookingId;
    private int           userId;
    private String        slotId;
    private String        vehicleNo;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double        amount;
    private String        status;     // active | completed | cancelled
    private LocalDateTime bookedAt;

    // Convenience fields (populated via JOIN)
    private String userFullName;
    private String slotType;

    public Booking() {}

    public Booking(int userId, String slotId, String vehicleNo,
                   LocalDateTime startTime, LocalDateTime endTime) {
        this.userId    = userId;
        this.slotId    = slotId;
        this.vehicleNo = vehicleNo;
        this.startTime = startTime;
        this.endTime   = endTime;
        this.status    = "active";
    }

    /** Hours between start and end (minimum 1). */
    public long getDurationHours() {
        long hrs = Duration.between(startTime, endTime).toHours();
        return Math.max(1, hrs);
    }

    // --- Getters & Setters ---
    public int           getBookingId()              { return bookingId;   }
    public void          setBookingId(int id)         { this.bookingId = id;}

    public int           getUserId()                  { return userId;      }
    public void          setUserId(int id)            { this.userId = id;   }

    public String        getSlotId()                  { return slotId;      }
    public void          setSlotId(String s)          { this.slotId = s;    }

    public String        getVehicleNo()               { return vehicleNo;   }
    public void          setVehicleNo(String v)       { this.vehicleNo = v; }

    public LocalDateTime getStartTime()               { return startTime;   }
    public void          setStartTime(LocalDateTime t){ this.startTime = t; }

    public LocalDateTime getEndTime()                 { return endTime;     }
    public void          setEndTime(LocalDateTime t)  { this.endTime = t;   }

    public double        getAmount()                  { return amount;      }
    public void          setAmount(double a)          { this.amount = a;    }

    public String        getStatus()                  { return status;      }
    public void          setStatus(String s)          { this.status = s;    }

    public LocalDateTime getBookedAt()                { return bookedAt;    }
    public void          setBookedAt(LocalDateTime t) { this.bookedAt = t;  }

    public String        getUserFullName()             { return userFullName;}
    public void          setUserFullName(String n)    { this.userFullName=n;}

    public String        getSlotType()                { return slotType;    }
    public void          setSlotType(String t)        { this.slotType = t;  }

    @Override
    public String toString() {
        return String.format("#%d | Slot: %-6s | Vehicle: %-12s | %s → %s | ₹%.0f | %s",
                bookingId, slotId, vehicleNo, startTime, endTime, amount, status.toUpperCase());
    }
}
