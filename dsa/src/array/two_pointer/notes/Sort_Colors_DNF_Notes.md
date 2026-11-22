# LeetCode 75: Sort Colors

## Dutch National Flag (DNF) Algorithm \| Easy Notes + Your Code

## 1. The problem in simple words

We are given an array containing only `0`, `1`, and `2`. We must
rearrange it in-place so all `0`s come first, then `1`s, then `2`s.

``` text
Input:  [1, 1, 0, 2, 0, 1, 2, 0, 2]
Output: [0, 0, 0, 1, 1, 1, 2, 2, 2]
```

Do not use a built-in sort. The follow-up asks for one pass and constant
extra space.

## 2. Brute-force idea

Your commented code compares each element with every element after it,
swapping when they are out of order.

``` java
for (int i = 0; i < nums.length - 1; i++) {
    for (int j = i + 1; j < nums.length; j++) {
        if (nums[i] > nums[j]) {
            int temp = nums[i];
            nums[i] = nums[j];
            nums[j] = temp;
        }
    }
}
```

-   Time: `O(n^2)`
-   Extra space: `O(1)`

Because the array contains only three values, we can do better.

## 3. The DNF idea: three pointers, four regions

``` java
int low = 0;
int mid = 0;
int high = nums.length - 1;
```

-   `low`: next position where a `0` should go.
-   `mid`: current element we are inspecting.
-   `high`: rightmost position that is still unknown, where a `2` can be
    placed.

``` mermaid
flowchart LR
    A["0 to low-1<br/>All 0s"] --- B["low to mid-1<br/>All 1s"]
    B --- C["mid to high<br/>Unknown / unsorted"]
    C --- D["high+1 to n-1<br/>All 2s"]
```

These are the loop's **invariants**:

1.  Indexes `0` through `low - 1` contain only `0`s.
2.  Indexes `low` through `mid - 1` contain only `1`s.
3.  Indexes `mid` through `high` are unknown and must be inspected.
4.  Indexes `high + 1` through `n - 1` contain only `2`s.

At the beginning, `low = mid = 0` and `high = n - 1`, so the confirmed
regions are empty.

The loop condition is `while (mid <= high)`. We continue while the
unknown region has at least one element. When `mid > high`, the unknown
region is empty and the array is sorted.

## 4. What to do for each value

### Case A: `nums[mid] == 0`

``` java
nums[mid] = nums[low];
nums[low] = 0;
low++;
mid++;
```

A `0` belongs on the left. Put it at `low`. The old value at `low` moves
to `mid`.

If `low < mid`, the old value at `low` was a `1`, so it is now in the
correct middle region. If `low == mid`, the zero is effectively left in
place. Therefore, both pointers can move forward.

### Case B: `nums[mid] == 1`

``` java
mid++;
```

A `1` already belongs in the middle region. Leave it there and inspect
the next element.

### Case C: `nums[mid] == 2`

``` java
nums[mid] = nums[high];
nums[high] = 2;
high--;
```

A `2` belongs on the right. Put it at `high`, then move `high` left.

**Do not increment `mid` here.** The value copied from `high` to `mid`
has not been inspected. It might be `0`, `1`, or `2`, so inspect it on
the next iteration.

``` mermaid
flowchart TD
    A{"mid <= high?"} -- No --> Z["Done: array is sorted"]
    A -- Yes --> B["Inspect nums[mid]"]
    B --> C{"What is its value?"}
    C -- "0" --> D["Put 0 at low"]
    D --> E["low++ and mid++"]
    E --> A
    C -- "1" --> F["Keep 1 in the middle"]
    F --> G["mid++"]
    G --> A
    C -- "2" --> H["Put 2 at high"]
    H --> I["high-- only"]
    I --> A
```

## 5. Your code, with clearer comments

``` java
import java.util.Arrays;

public class SortColors {

    public static void main(String[] args) {
        int[] nums = {1, 1, 0, 2, 0, 1, 2, 0, 2};
        System.out.println(Arrays.toString(sortColorsOptimal(nums)));
    }

    static int[] sortColorsOptimal(int[] nums) {
        int n = nums.length;

        // low: next position for a 0
        // mid: current element to inspect
        // high: rightmost position that is still unknown
        int low = 0, mid = 0, high = n - 1;

        // The unknown region is nums[mid..high].
        while (mid <= high) {

            if (nums[mid] == 0) {
                // Put 0 at the left boundary.
                // The value at low moves to mid.
                nums[mid] = nums[low];
                nums[low] = 0;

                // Expand the confirmed 0 and 1 regions.
                low++;
                mid++;

            } else if (nums[mid] == 1) {
                // 1 is already in the middle region.
                mid++;

            } else { // nums[mid] == 2
                // Put 2 at the right boundary.
                // The replacement at mid is still unknown,
                // so do NOT increment mid yet.
                nums[mid] = nums[high];
                nums[high] = 2;
                high--;
            }
        }

        return nums;
    }
}
```

Expected output:

``` text
[0, 0, 0, 1, 1, 1, 2, 2, 2]
```

On LeetCode, the expected method signature is usually
`public void sortColors(int[] nums)`. The method above returns the array
for your standalone `main()` example. Both sort in-place.

## 6. Dry run with your exact input

Initial array:

``` text
[1, 1, 0, 2, 0, 1, 2, 0, 2]
low = 0, mid = 0, high = 8
```

  ---------------------------------------------------------------------------------------------
        Step   Value at Action         Array after action           `low`      `mid`     `high`
                  `mid`                                                              
                 before                                                              
                 action                                                              
  ---------- ---------- -------------- ----------------------- ---------- ---------- ----------
           1          1 Keep 1;        `[1,1,0,2,0,1,2,0,2]`            0          1          8
                        `mid++`                                                      

           2          1 Keep 1;        `[1,1,0,2,0,1,2,0,2]`            0          2          8
                        `mid++`                                                      

           3          0 Move 0 left;   `[0,1,1,2,0,1,2,0,2]`            1          3          8
                        both advance                                                 

           4          2 Move 2 right;  `[0,1,1,2,0,1,2,0,2]`            1          3          7
                        `high--`                                                     

           5          2 Recheck        `[0,1,1,0,0,1,2,2,2]`            1          3          6
                        replacement;                                                 
                        move 2 right                                                 

           6          0 Move 0 left;   `[0,0,1,1,0,1,2,2,2]`            2          4          6
                        both advance                                                 

           7          0 Move 0 left;   `[0,0,0,1,1,1,2,2,2]`            3          5          6
                        both advance                                                 

           8          1 Keep 1;        `[0,0,0,1,1,1,2,2,2]`            3          6          6
                        `mid++`                                                      

           9          2 Move 2 right;  `[0,0,0,1,1,1,2,2,2]`            3          6          5
                        `high--`                                                     
  ---------------------------------------------------------------------------------------------

Now `mid = 6` and `high = 5`. Since `mid > high`, the unknown region is
empty and the loop stops.

### The key moment

At step 4, `mid` sees a `2`. The value at `high` is also `2`, so the
array looks unchanged, but `high` moves left. At step 5, `mid` still
sees `2`; it must process that value again. This is why `mid` does not
increment in the `2` case.

## 7. Why is this one pass?

Each iteration shrinks the unknown region `mid..high` by at least one:

-   `0`: `mid` increases.
-   `1`: `mid` increases.
-   `2`: `high` decreases.

Each element is handled a constant number of times.

-   Time complexity: `O(n)`
-   Extra space: `O(1)`
-   One traversal of the unknown region
-   In-place, without library sorting

## 8. Alternative: count and overwrite

Another solution is:

1.  Count the number of `0`s, `1`s, and `2`s.
2.  Overwrite the array with that many `0`s, then `1`s, then `2`s.

This is also `O(n)` time and `O(1)` extra space, but uses two
traversals: one to count and another to write. DNF satisfies the
one-pass follow-up.

## 9. Common mistakes

1.  **Using `while (mid < high)`:** when `mid == high`, one unknown
    element remains. Use `mid <= high`.
2.  **Incrementing `mid` in the `2` case:** the replacement from `high`
    has not been inspected.
3.  **Forgetting to increment `low` in the `0` case:** the confirmed
    zero region must grow.
4.  **Thinking `low` points to the last zero:** it points to the next
    position where a zero should go. Confirmed zeros are `0..low-1`.
5.  **Thinking `high` points to the first two:** it marks the rightmost
    unknown position. Confirmed twos are `high+1..n-1`.
6.  **Forgetting the invariant:** always keep the four regions correct.

## 10. Interview-ready explanation

> The Dutch National Flag algorithm sorts an array containing 0s, 1s,
> and 2s in one pass using three pointers: `low`, `mid`, and `high`. The
> region before `low` contains 0s, the region from `low` to `mid - 1`
> contains 1s, and the region after `high` contains 2s. The region from
> `mid` to `high` is unknown. If `nums[mid]` is 0, I move it to the left
> and increment both `low` and `mid`. If it is 1, I increment `mid`. If
> it is 2, I move it to the right and decrement `high`, without
> incrementing `mid`, because the replacement element must be checked.
> The algorithm takes `O(n)` time and `O(1)` extra space.

## 11. Likely interview questions

**Q1. Why do we need three pointers?**\
To track the left boundary for 0s, the current element, and the right
boundary for 2s.

**Q2. Why does `mid` not move when it finds 2?**\
The replacement value from `high` is unknown and must be inspected.

**Q3. Why is the loop condition `mid <= high`?**\
An unknown element remains when the pointers are equal.

**Q4. What is the loop invariant?**\
The left region contains only 0s, the confirmed middle region only 1s,
and the right region only 2s. Everything from `mid` to `high` is
unclassified.

**Q5. What are the time and space complexities?**\
`O(n)` time and `O(1)` extra space.

**Q6. Can we solve it without DNF?**\
Yes. Count the values and overwrite the array. That is linear time but
requires two traversals.

**Q7. Does this generalize to any array?**\
The exact three-way solution relies on three categories, but the
partitioning idea generalizes to pivot partitioning and related
problems.

## 12. Quick self-test

1.  If `nums[mid] == 1`, which pointer changes?
2.  If `nums[mid] == 2`, why must `mid` stay still?
3.  What does the range `high + 1` through `n - 1` guarantee?
4.  When does the loop stop?
5.  Why is extra space `O(1)`?

**Answers**

1.  Only `mid`.
2.  The replacement value is still unknown.
3.  Every value in that range is `2`.
4.  When `mid > high`, so the unknown region is empty.
5.  Only three integer pointers are used, regardless of array length.

## Final memory trick

**0 goes left:** `low++`, `mid++`\
**1 stays:** `mid++`\
**2 goes right:** `high--`, recheck `mid`
