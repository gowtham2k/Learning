# LeetCode 42: Trapping Rain Water

## Two-Pointer Approach \| Step-by-step Java Explanation

## 1. Problem understanding

You are given an integer array `height`. Each element represents the
height of a vertical bar, and every bar has a width of `1`.

Your task is to calculate how many units of rainwater can be trapped
between the bars.

``` java
int[] height = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};
```

**Expected output: `6`**

A bar cannot trap water by itself. Water needs a boundary on its left, a
boundary on its right, and space between them.

## 2. The key water formula

For any index `i`, the amount of water trapped is determined by the
shorter of the tallest boundaries on its two sides.

-   `leftMax`: tallest bar from index `0` through `i`.
-   `rightMax`: tallest bar from index `i` through the last index.
-   `height[i]`: height of the current bar.

The formula is:

\[ waterAtI = `\min`{=tex}(leftMax, rightMax) - height\[i\] \]

Why use `min()`? Water cannot rise above the shorter boundary. If the
left boundary is height `3` and the right boundary is height `5`, water
can only reach height `3`.

Example:

``` text
leftMax  = 3
rightMax = 5
height[i] = 1

water = min(3, 5) - 1
      = 2 units
```

The current bar is subtracted because the bar itself occupies part of
the space.

## 3. Brute-force approach

For every index:

1.  Scan from the beginning to the current index to find `leftMax`.
2.  Scan from the current index to the end to find `rightMax`.
3.  Calculate `min(leftMax, rightMax) - height[i]`.
4.  Add that amount to the total.

Example: at index `5` in the sample array:

``` text
height = [0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1]
                              ^
                           index 5
```

-   Left maximum = `2`
-   Right maximum = `3`
-   Current height = `0`
-   Water = `min(2, 3) - 0 = 2`

This approach repeatedly scans the array to find maximums.

**Complexity** - Time: `O(n²)` because each index may trigger two
scans. - Extra space: `O(1)`.

With `n` as large as `20,000`, the nested scanning can be too slow.

## 4. What should we optimize?

The brute-force approach repeatedly calculates maximum heights that
overlap with work already done.

When moving from left to right, we do not need to rescan all earlier
elements. We can remember the highest bar seen so far in a variable.

The same idea works from right to left.

We can maintain: - the highest bar encountered from the left; - the
highest bar encountered from the right.

The two-pointer approach maintains these maximums while moving inward,
without creating two extra arrays.

## 5. Two-pointer intuition

Use two pointers:

-   `left` starts at index `0`.
-   `right` starts at index `height.length - 1`.

Also maintain:

-   `left_max`: highest bar encountered from the left so far.
-   `right_max`: highest bar encountered from the right so far.
-   `water`: total water accumulated.

The important decision is: **which side can we safely process next?**

The smaller maximum is the limiting boundary.

-   If `left_max < right_max`, process the left side.
-   Otherwise, process the right side.

Why is this safe?

Suppose:

``` text
left_max = 3
right_max = 5
```

We already know that a right boundary of at least `5` exists, while the
left boundary is only `3`. The water level on the left side cannot
exceed `3`.

Therefore:

\[ `\min`{=tex}(leftMax, rightMax) = leftMax \]

For the left position being processed, we can calculate:

\[ water = leftMax - height\[left\] \]

We do not need to search the remaining right side again. The known right
maximum is already at least as high as the left maximum.

The same reasoning applies in reverse when `right_max <= left_max`.

> Important: Compare `left_max` with `right_max`, not merely
> `height[left]` with `height[right]`. The maximum variables remember
> the tallest bars encountered so far.

## 6. Initialize the pointers and maximums

``` java
int left = 0;
int right = height.length - 1;

int water = 0;

int left_max = height[left];
int right_max = height[right];
```

For the sample input:

``` text
left = 0
right = 11

left_max = height[0]  = 0
right_max = height[11] = 1

water = 0
```

The maximums start at the endpoint heights because those endpoint bars
have already been encountered.

In this implementation, do not initialize both maximums to zero.
Initialize them using the starting pointer positions.

## 7. The while-loop condition

``` java
while (left < right) {
    // process one side
}
```

The pointers move towards each other. Once they meet, there is no
unprocessed position between them, so the loop stops.

## 8. Processing the left side

``` java
if (left_max < right_max) {

    left++;

    left_max = Math.max(left_max, height[left]);

    water += left_max - height[left];
}
```

Understand each line:

### Step 1: Move left

``` java
left++;
```

Move the left pointer one position to the right. We process the new
position.

### Step 2: Update the maximum seen from the left

``` java
left_max = Math.max(left_max, height[left]);
```

Compare the previous maximum with the current bar.

For example:

``` text
previous left_max = 2
current height   = 0

Math.max(2, 0) = 2
```

The maximum does not decrease. It remembers the tallest bar encountered
so far.

If the current bar is taller, the maximum is updated to that height.

### Step 3: Add water at this position

``` java
water += left_max - height[left];
```

The water level on this processed left position is `left_max`, because
`left_max` is the limiting side and the right maximum is known to be at
least as large.

Subtract the current bar's height because the bar itself occupies that
space.

Example:

``` text
left_max = 2
height[left] = 0

water added = 2 - 0 = 2
```

## 9. Processing the right side

``` java
else {

    right--;

    right_max = Math.max(right_max, height[right]);

    water += right_max - height[right];
}
```

This is the mirror image of the left-side logic.

### Step 1: Move right

``` java
right--;
```

Move the right pointer one position to the left.

### Step 2: Update the maximum seen from the right

``` java
right_max = Math.max(right_max, height[right]);
```

Compare the previous right maximum with the current bar and keep the
larger value.

### Step 3: Add water at this position

``` java
water += right_max - height[right];
```

The right maximum determines the water level for this position because
the right side is the limiting side.

Example:

``` text
right_max = 3
height[right] = 1

water added = 3 - 1 = 2
```

The two branches perform the same calculation from opposite directions.

## 10. Complete Java solution

``` java
class Solution {
    public int trap(int[] height) {

        int left = 0;
        int right = height.length - 1;

        int water = 0;

        int left_max = height[left];
        int right_max = height[right];

        while (left < right) {

            if (left_max < right_max) {

                left++;

                left_max = Math.max(left_max, height[left]);

                water += left_max - height[left];

            } else {

                right--;

                right_max = Math.max(right_max, height[right]);

                water += right_max - height[right];
            }
        }

        return water;
    }
}
```

## 11. Dry run of the complete example

Input:

``` java
int[] height = {0, 1, 0, 2, 1, 0, 1, 3, 2, 1, 2, 1};
```

Initial state:

``` text
left = 0
right = 11
left_max = 0
right_max = 1
water = 0
```

The loop compares `left_max` and `right_max`. It moves one pointer,
updates that side's maximum, and adds water at the newly reached index.

  --------------------------------------------------------------------------
        Step Side          Index     Height    Maximum      Water      Total
             moved     processed                  used      added      water
  ---------- ------- ----------- ---------- ---------- ---------- ----------
           1 Left              1          1          1          0          0

           2 Right            10          2          2          0          0

           3 Left              2          0          1          1          1

           4 Left              3          2          2          0          1

           5 Right             9          1          2          1          2

           6 Right             8          2          2          0          2

           7 Right             7          3          3          0          2

           8 Left              4          1          2          1          3

           9 Left              5          0          2          2          5

          10 Left              6          1          2          1          6

          11 Left              7          3          3          0          6
  --------------------------------------------------------------------------

At the end:

``` text
left = 7
right = 7
```

The condition `left < right` is false, so the loop stops.

``` java
return water; // 6
```

**Expected output: `6`**

Note: Each iteration moves one pointer and processes the index it
reaches. The table records the maximum used for that processed index.

## 12. Why the algorithm is correct

The key is that we process the side with the smaller maximum.

If:

``` text
left_max < right_max
```

then:

\[ `\min`{=tex}(leftMax,rightMax)=leftMax \]

The right side already has a boundary at least as tall as `left_max`.
Therefore, the water at the next left position is determined by
`left_max`, and we can safely calculate:

\[ leftMax-height\[left\] \]

If:

``` text
right_max <= left_max
```

then:

\[ `\min`{=tex}(leftMax,rightMax)=rightMax \]

The water at the next right position is determined by `right_max`, so we
calculate:

\[ rightMax-height\[right\] \]

This is why we do not need to calculate complete left and right maximum
arrays.

## 13. Complexity analysis

  Approach                       Time complexity   Extra space
  ------------------------------ ----------------- -------------
  Brute force                    `O(n²)`           `O(1)`
  Prefix/suffix maximum arrays   `O(n)`            `O(n)`
  Two pointers                   `O(n)`            `O(1)`

**Time: `O(n)`**

Each iteration moves either `left` forward or `right` backward. Each
pointer moves only in one direction, so the total number of iterations
is linear in the array length.

**Extra space: `O(1)`**

Only a fixed number of variables are used. No additional arrays are
created.

## 14. Common mistakes to avoid

1.  **Comparing current bar heights instead of maximums.** Use
    `left_max < right_max`, not `height[left] < height[right]`.
2.  **Updating the maximum incorrectly.** Use
    `Math.max(previousMax, currentHeight)` so the maximum never
    decreases.
3.  **Forgetting to subtract the current bar.** Water is
    `maximum - currentHeight`, not just the maximum.
4.  **Initializing maximums to zero in this exact implementation.**
    Initialize them with `height[left]` and `height[right]`, since the
    pointers begin at those positions and move before processing the
    next position.
5.  **Using the wrong loop condition.** This implementation uses
    `while (left < right)`.
6.  **Moving both pointers in one iteration.** Only one side is
    processed in each iteration.

## 15. Interview-ready explanation

If an interviewer asks you to explain the approach, you can say:

"I use two pointers, one starting at the beginning and the other at the
end of the array. I maintain the maximum height encountered so far from
each side. At every iteration, I compare these two maximums. If the left
maximum is smaller, I move the left pointer because the left side is the
limiting boundary, so the water at the new left position can be
calculated using `leftMax - height[left]`. Otherwise, I process the
right side using `rightMax - height[right]`. I keep adding the trapped
water until the pointers meet. This avoids repeatedly scanning for
maximums and avoids extra arrays, giving O(n) time and O(1) extra
space."

## 16. Quick revision sheet

**Core intuition:** The smaller of the two maximum boundaries determines
the water level for the side we process.

**Initialization:**

``` java
left = 0;
right = height.length - 1;

left_max = height[left];
right_max = height[right];

water = 0;
```

**Pointer decision:**

``` java
if (left_max < right_max) {
    // Process left
} else {
    // Process right
}
```

**Left processing:**

``` java
left++;
left_max = Math.max(left_max, height[left]);
water += left_max - height[left];
```

**Right processing:**

``` java
right--;
right_max = Math.max(right_max, height[right]);
water += right_max - height[right];
```

**Stop condition:**

``` java
while (left < right)
```

**Complexity:** - Time: `O(n)` - Extra space: `O(1)`

**Remember:** The two-pointer technique is not just moving two pointers
towards each other. The important part is deciding which side is safe to
process first by comparing the maximum heights encountered so far.

## 17. Practice questions

1.  Why do we compare `left_max` and `right_max` instead of
    `height[left]` and `height[right]`?
2.  Why is it safe to calculate left-side water when
    `left_max < right_max`?
3.  Why do we update `left_max` before calculating water?
4.  Why do we subtract `height[left]` or `height[right]`?
5.  Why does the algorithm use O(1) extra space?
6.  What would happen if both maximums were initialized to zero in this
    exact implementation?

Try implementing the solution from memory and explaining the
pointer-movement decision aloud. If you can explain why the smaller
maximum is safe to process, you understand the central idea of the
problem.


---

# 18. Mermaid diagrams for visual understanding

These diagrams show the problem flow, the pointer decision, and how the two branches calculate water. Mermaid diagrams are supported in many Markdown editors, including GitHub and compatible note-taking tools.

## Diagram 1: Overall problem-solving flow

```mermaid
flowchart TD
    A([Start]) --> B[Receive height array]
    B --> C[Initialize left = 0 and right = n - 1]
    C --> D[Initialize leftMax and rightMax from endpoint heights]
    D --> E[Initialize total water = 0]
    E --> F{left < right?}
    F -- No --> G[Return total water]
    G --> H([End])
    F -- Yes --> I{leftMax < rightMax?}
    I -- Yes --> J[Move left pointer: left++]
    J --> K[Update leftMax = max(leftMax, height[left])]
    K --> L[Add leftMax - height[left] to water]
    L --> F
    I -- No --> M[Move right pointer: right--]
    M --> N[Update rightMax = max(rightMax, height[right])]
    N --> O[Add rightMax - height[right] to water]
    O --> F
```

**How to read it:**

1. Initialize pointers at opposite ends of the array.
2. While they have not met, compare the maximum heights seen from each side.
3. Process the side with the smaller maximum.
4. Update that side's maximum and add the water at the newly reached index.
5. Repeat until the pointers meet, then return the accumulated water.

## Diagram 2: Why do we move the side with the smaller maximum?

Suppose the maximum heights encountered so far are:

```text
leftMax  = 3
rightMax = 5
```

The right side has a boundary at least as high as `5`. The left side is the limiting boundary, so the water level for the next left position is known: it cannot exceed `3`.

```mermaid
flowchart TD
    A["Compare leftMax and rightMax"] --> B{"leftMax < rightMax?"}
    B -- Yes --> C["Left side is the limiting side"]
    C --> D["Water level is leftMax"]
    D --> E["Process left pointer"]
    B -- No --> F["Right side is the limiting side"]
    F --> G["Water level is rightMax"]
    G --> H["Process right pointer"]
```

The mathematical reason:

- If `leftMax < rightMax`, then `min(leftMax, rightMax) = leftMax`.
- If `rightMax <= leftMax`, then `min(leftMax, rightMax) = rightMax`.

That is why we can calculate water on the selected side without rescanning the other side.

## Diagram 3: What happens when processing the left side?

```mermaid
flowchart TD
    A["leftMax < rightMax"] --> B["left++"]
    B --> C["Read height[left]"]
    C --> D["leftMax = max(leftMax, height[left])"]
    D --> E["waterAtPosition = leftMax - height[left]"]
    E --> F["Add waterAtPosition to total water"]
    F --> G["Return to while condition"]
```

Example:

```text
leftMax = 2
height[left] = 0

water added = 2 - 0 = 2
```

The current bar occupies zero height, so the full height of `2` can hold water.

## Diagram 4: What happens when processing the right side?

```mermaid
flowchart TD
    A["rightMax <= leftMax"] --> B["right--"]
    B --> C["Read height[right]"]
    C --> D["rightMax = max(rightMax, height[right])"]
    D --> E["waterAtPosition = rightMax - height[right]"]
    E --> F["Add waterAtPosition to total water"]
    F --> G["Return to while condition"]
```

Example:

```text
rightMax = 3
height[right] = 1

water added = 3 - 1 = 2
```

The current bar occupies height `1`, leaving `2` units for water.

## Diagram 5: Pointer movement on the sample array

Sample:

```text
Index:   0  1  2  3  4  5  6  7  8  9  10 11
Height:  0  1  0  2  1  0  1  3  2  1   2  1
```

At the beginning, `left = 0` and `right = 11`. Each iteration moves exactly one pointer inward. The sequence below shows which side is processed at each step.

```mermaid
flowchart LR
    A["Start<br/>L=0, R=11"] --> B["Left<br/>process index 1"]
    B --> C["Right<br/>process index 10"]
    C --> D["Left<br/>process index 2"]
    D --> E["Left<br/>process index 3"]
    E --> F["Right<br/>process index 9"]
    F --> G["Right<br/>process index 8"]
    G --> H["Right<br/>process index 7"]
    H --> I["Left<br/>process index 4"]
    I --> J["Left<br/>process index 5"]
    J --> K["Left<br/>process index 6"]
    K --> L["Left<br/>process index 7"]
    L --> M(["Pointers meet<br/>total water = 6"])
```

The pointer may reach an index that was already reached by the other pointer at the final meeting. The loop condition `left < right` ensures that the meeting position is not processed twice.

## Diagram 6: Brute force versus two pointers

```mermaid
flowchart TB
    A["Trapping Rain Water"] --> B["Brute force"]
    A --> C["Two-pointer optimization"]
    B --> D["For every index, scan left and right"]
    D --> E["Repeated maximum calculations"]
    E --> F["Time: O(n²)<br/>Extra space: O(1)"]
    C --> G["Maintain leftMax and rightMax"]
    G --> H["Process the side with the smaller maximum"]
    H --> I["Each pointer moves inward"]
    I --> J["Time: O(n)<br/>Extra space: O(1)"]
```

## Diagram 7: The left-side calculation as a mini decision

```mermaid
flowchart TD
    A["Move left to the next index"] --> B["Compare current height with leftMax"]
    B --> C{"Is current height greater?"}
    C -- Yes --> D["Update leftMax to current height"]
    C -- No --> E["Keep the old leftMax"]
    D --> F["Calculate leftMax - height[left]"]
    E --> F
    F --> G["Add result to total water"]
```

This diagram emphasizes that `leftMax` never decreases. If the current bar is taller, it becomes the new maximum. Otherwise, the previous maximum remains the boundary.

## Diagram 8: Complexity at a glance

```mermaid
flowchart TD
    A["Two-pointer algorithm"] --> B["One while loop"]
    B --> C["Each iteration moves left OR right"]
    C --> D["Pointers only move inward"]
    D --> E["At most linear number of moves"]
    E --> F["Time complexity: O(n)"]
    A --> G["Fixed variables only"]
    G --> H["No extra arrays"]
    H --> I["Extra space: O(1)"]
```

## How to use these diagrams while studying

1. Read **Diagram 1** to remember the complete algorithm flow.
2. Read **Diagram 2** until the smaller-maximum decision makes sense. This is the most important idea.
3. Read **Diagrams 3 and 4** to remember the left and right code branches.
4. Use **Diagram 5** alongside the dry-run table to follow pointer movement.
5. Use **Diagrams 6 and 8** when revising the optimization and complexity.

**Final mental model:** Compare the maximum boundaries. Process the side with the smaller maximum, update its maximum, calculate water at that position, and move inward.
