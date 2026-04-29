package com.parkease.model;

/**
 * Model class representing a physical parking slot.
 */
public class ParkingSlot {
    private String slotId;       // e.g. "A-05"
    private char   floor;
    private int    slotNumber;
    private String type;         // car | bike | ev | handicap
    private double ratePerHour;
    private String status;       // available | booked

    public ParkingSlot() {}

    public ParkingSlot(String slotId, char floor, int slotNumber,
                       String type, double ratePerHour, String status) {
        this.slotId      = slotId;
        this.floor       = floor;
        this.slotNumber  = slotNumber;
        this.type        = type;
        this.ratePerHour = ratePerHour;
        this.status      = status;
    }

    // --- Getters & Setters ---
    public String getSlotId()               { return slotId;      }
    public void   setSlotId(String id)      { this.slotId = id;   }

    public char   getFloor()                { return floor;       }
    public void   setFloor(char f)          { this.floor = f;     }

    public int    getSlotNumber()           { return slotNumber;  }
    public void   setSlotNumber(int n)      { this.slotNumber = n;}

    public String getType()                 { return type;        }
    public void   setType(String t)         { this.type = t;      }

    public double getRatePerHour()          { return ratePerHour; }
    public void   setRatePerHour(double r)  { this.ratePerHour = r;}

    public String getStatus()               { return status;      }
    public void   setStatus(String s)       { this.status = s;    }

    public boolean isAvailable()            { return "available".equals(status); }

    @Override
    public String toString() {
        return String.format("%-6s | %-8s | ₹%.0f/hr | %s",
                slotId, type, ratePerHour, status.toUpperCase());
    }
}
