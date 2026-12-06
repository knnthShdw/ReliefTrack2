/** A family that may receive relief goods. */
public class Household {
    private final String householdId;
    private String headName;
    private String purok;
    private int memberCount;

    public Household(String householdId, String headName, String purok, int memberCount) {
        this.householdId = householdId;
        setHeadName(headName);
        setPurok(purok);
        setMemberCount(memberCount);
    }

    public String getHouseholdId() { return householdId; }
    public String getHeadName()    { return headName; }
    public String getPurok()       { return purok; }
    public int getMemberCount()    { return memberCount; }

    public final void setHeadName(String headName) {
        if (headName == null || headName.trim().isEmpty()) {
            throw new IllegalArgumentException("Head of household cannot be empty.");
        }
        this.headName = headName.trim();
    }

    public final void setPurok(String purok) {
        if (purok == null || purok.trim().isEmpty()) {
            throw new IllegalArgumentException("Purok cannot be empty.");
        }
        this.purok = purok.trim();
    }

    public final void setMemberCount(int memberCount) {
        if (memberCount < 1) {
            throw new IllegalArgumentException("A household must have at least 1 member.");
        }
        this.memberCount = memberCount;
    }

    @Override
    public String toString() {
        return householdId + " | " + headName + " | " + purok + " | " + memberCount + " member(s)";
    }
}
