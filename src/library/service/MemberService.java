package library.service;

import library.exception.LibraryExceptions;
import library.model.Member;
import library.util.IdGenerator;

import java.util.*;

/**
 * Manages library members: registration, lookup, updates.
 * Demonstrates: Collections (HashMap, ArrayList), Exception Handling.
 */
public class MemberService {

    // HashMap: memberId → Member for O(1) lookup
    private final Map<String, Member> members;

    public MemberService() {
        this.members = new HashMap<>();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Registration
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Registers a new library member.
     * @return The newly created Member object.
     */
    public Member registerMember(String name, String email, String phone) {
        // Check for duplicate email
        for (Member existing : members.values()) {
            if (existing.getEmail().equalsIgnoreCase(email)) {
                throw LibraryExceptions.duplicateEntry("Member with email", email);
            }
        }

        String id = IdGenerator.nextMemberId();
        Member member = new Member(id, name, email, phone);
        members.put(id, member);
        return member;
    }

    /**
     * Loads a member directly (used during startup from file).
     */
    public void loadMember(Member member) {
        members.put(member.getMemberId(), member);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Lookup
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Finds a member by ID.
     * @throws RuntimeException (MemberNotFoundException) if not found.
     */
    public Member findById(String memberId) {
        Member member = members.get(memberId.toUpperCase());
        if (member == null) {
            throw LibraryExceptions.memberNotFound(memberId);
        }
        return member;
    }

    /**
     * Searches members by partial name match (case-insensitive).
     */
    public List<Member> searchByName(String name) {
        String lower = name.toLowerCase();
        List<Member> results = new ArrayList<>();
        for (Member member : members.values()) {
            if (member.getName().toLowerCase().contains(lower)) {
                results.add(member);
            }
        }
        return results;
    }

    /**
     * Returns all members sorted by name.
     */
    public List<Member> getAllMembers() {
        List<Member> all = new ArrayList<>(members.values());
        // Sort by name — demonstrates Comparator and sorting
        all.sort(Comparator.comparing(Member::getName));
        return all;
    }

    /**
     * Returns members who currently have borrowed items.
     */
    public List<Member> getActiveMembers() {
        List<Member> active = new ArrayList<>();
        for (Member member : members.values()) {
            if (member.getBorrowCount() > 0) active.add(member);
        }
        return active;
    }

    /**
     * Updates a member's contact details.
     */
    public void updateMember(String memberId, String newName,
                              String newEmail, String newPhone) {
        Member member = findById(memberId);
        if (newName  != null && !newName.isEmpty())  member.setName(newName);
        if (newEmail != null && !newEmail.isEmpty()) member.setEmail(newEmail);
        if (newPhone != null && !newPhone.isEmpty()) member.setPhone(newPhone);
    }

    /**
     * Removes a member. Only allowed if they have no borrowed items.
     */
    public void removeMember(String memberId) {
        Member member = findById(memberId);
        if (member.getBorrowCount() > 0) {
            throw new RuntimeException(
                "Cannot remove member '" + memberId + "'. They have "
                + member.getBorrowCount() + " unreturned item(s).");
        }
        members.remove(memberId);
    }

    public int getTotalMemberCount()  { return members.size(); }
    public int getActiveMemberCount() { return getActiveMembers().size(); }
}
