ResourceHashTable — Trace Table

Owner: Khalid Fahd
Structure: Hash table, separate chaining, table size 101 (from 'team_parameters.csv')

Hash function

private int hash(String key) {
    int hash = 0;
    for (int i = 0; i < key.length(); i++) {
        hash = (31 * hash + key.charAt(i)) % tableSize;
    }
    return hash;
}


Polynomial rolling hash. Each character's ASCII code is folded into a running total, multiplied by 31 each step, and reduced mod 101 to keep it within array bounds.

In the hash function above;

'hash("RS001")': RS001 hashs to 98

'hash("RS039")': RS039 hashs to 98

This is a collision. Using separate
Starting from an empty table, inserting resources in this order:

| Key | Index | Bucket state before | Action | Bucket state after |
|---|---|---|---|---|
| put("RS001", ...) | 98 | empty | new head node created | 'table[98] → RS001 → null' |
| put("RS039", ...) | 98 | 'RS001 → null' | collision — RS039 inserted at head, '.next' set to old head | 'table[98] → RS039 → RS001 → null' |
| get("RS001") | 98 | — | walk chain: RS039 (no match) → RS001 (match) → return value | unchanged |
| get("RS039") | 98 | — | walk chain: RS039 (match on first node) → return value | unchanged |

Remove trace
Removing "RS001" from the state above ('table[98] → RS039 → RS001 → null'):

| Step | current | previous | Check | Action |
|---|---|---|---|---|
| 1 | RS039 | null | key ≠ "RS001" | advance: previous = RS039, current = RS001 |
| 2 | RS001 | RS039 | key = "RS001", match | previous != null → 'previous.next = current.next' (i.e. 'RS039.next = null') |

Resulting state: 'table[98] → RS039 → null'

RS001 is unreferenced and garbage collected. RS039 remains reachable and chain integrity is preserved.
