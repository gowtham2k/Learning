package array.two_pointer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * ============================================================
 * LEETCODE 15: 3SUM
 * ============================================================
 *
 * PROBLEM:
 *
 * Given an integer array nums, return all unique triplets:
 *
 * nums[i] + nums[j] + nums[k] == 0
 *
 * Conditions:
 * 1. i != j, i != k, and j != k.
 * 2. The solution must not contain duplicate triplets.
 * 3. The order of the output and triplets does not matter.
 *
 * Example 1:
 * Input  : [-1, 0, 1, 2, -1, -4]
 * Output : [[-1, -1, 2], [-1, 0, 1]]
 *
 * Explanation:
 * (-1) + 0 + 1  = 0
 * (-1) + 2 + (-1) = 0
 *
 * The distinct triplets are:
 * [-1, -1, 2]
 * [-1, 0, 1]
 *
 * Example 2:
 * Input  : [0, 1, 1]
 * Output : []
 *
 * Example 3:
 * Input  : [0, 0, 0]
 * Output : [[0, 0, 0]]
 *
 *
 * CONSTRAINTS:
 *
 * 3 <= nums.length <= 3000
 *
 * -100000 <= nums[i] <= 100000
 *
 * ============================================================
 * BRUTE FORCE APPROACH
 * ============================================================
 *
 * We can solve this problem using three nested loops.
 *
 * for (int i = 0; i < n - 2; i++) {
 *     for (int j = i + 1; j < n - 1; j++) {
 *         for (int k = j + 1; k < n; k++) {
 *
 *             int sum = nums[i] + nums[j] + nums[k];
 *
 *             if (sum == 0) {
 *                 // Store the triplet
 *             }
 *         }
 *     }
 * }
 *
 * We use three loops because we need to select three
 * different elements from the array.
 *
 * Time Complexity: O(n^3)
 *
 * If n = 3000:
 *
 * n^3 = 3000 * 3000 * 3000
 *     = 27,000,000,000
 *     = 27 billion (rough upper-bound scale)
 *
 * This is too slow for the given constraint.
 *
 * Therefore, we need an optimized solution.
 *
 *
 * ============================================================
 * WHICH APPROACH SHOULD WE USE?
 * ============================================================
 *
 * 1. Two Pointers
 *    Useful for finding pairs efficiently, especially in
 *    a sorted array.
 *
 * 2. Sliding Window
 *    Useful for contiguous subarrays or substrings where
 *    we maintain and update a window.
 *
 * 3. Prefix Sum
 *    Useful for cumulative sums, range-sum queries, and
 *    certain subarray-sum problems.
 *
 * 4. Kadane's Algorithm
 *    Finds the maximum sum of a non-empty contiguous
 *    subarray.
 *
 * Sliding Window, Prefix Sum, and Kadane's Algorithm are
 * not the natural standard solutions for this 3Sum problem.
 *
 * We need to find THREE elements whose sum is zero.
 *
 * The standard optimized solution is:
 *
 *     One outer loop + Two Pointers
 *
 * We fix one number using the outer loop.
 * Then we find the other two numbers using left and right
 * pointers inside a while loop.
 *
 *
 * ============================================================
 * WHY DO WE SORT THE ARRAY?
 * ============================================================
 *
 * Two Pointers relies on the sorted order of the array
 * for this sum-based approach.
 *
 * If the array is unsorted, we cannot reliably decide
 * which pointer to move based on the current sum.
 *
 * Therefore, sort the array first.
 *
 * Original:
 * [-1, 0, 2, 0, -1, -1, 3, 2, 0, 1]
 *
 * After sorting:
 * [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
 *
 *
 * ============================================================
 * INTEGER RANGE
 * ============================================================
 *
 * Each nums[i] is between -100000 and 100000.
 *
 * The sum of three elements is between -300000 and 300000.
 *
 * This fits comfortably within Java's int range.
 *
 * Therefore, int is sufficient for calculating the sum.
 *
 *
 * ============================================================
 * OPTIMIZED APPROACH: TWO POINTERS
 * ============================================================
 *
 * Step 1:
 * Sort the array.
 *
 * Step 2:
 * Use the outer loop to fix the first number, nums[i].
 *
 * Step 3:
 * Initialize:
 *
 *     left = i + 1
 *     right = nums.length - 1
 *
 * Step 4:
 * Calculate:
 *
 *     sum = nums[i] + nums[left] + nums[right]
 *
 * Step 5:
 *
 * If sum == 0:
 *     We found a valid triplet.
 *
 * If sum > 0:
 *     The sum is too large, so move right backward.
 *     right--
 *
 * If sum < 0:
 *     The sum is too small, so move left forward.
 *     left++
 *
 * Step 6:
 * Skip duplicate values to avoid duplicate triplets.
 *
 *
 * ============================================================
 * DUPLICATE TRIPLETS: WHY DO WE NEED TO SKIP THEM?
 * ============================================================
 *
 * Sorted array:
 *
 * [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
 *
 * Consider the triplet:
 *
 * [-1, -1, 2]
 *
 * We may find this triplet using the first -1 as nums[i].
 *
 * If we move i to the next -1, we may find the same
 * triplet again.
 *
 * To prevent this, skip duplicate nums[i] values:
 *
 * if (i > 0 && nums[i] == nums[i - 1]) {
 *     continue;
 * }
 *
 * This prevents repeating the same first number.
 *
 *
 * We must also skip duplicates for left and right.
 *
 * Suppose we have found:
 *
 * [-1, 0, 1]
 *
 * There are multiple zeros in the sorted array.
 * If left moves to another zero without skipping duplicates,
 * we may add [-1, 0, 1] again.
 *
 * Therefore, after finding a valid triplet:
 *
 * 1. Skip duplicate left values.
 * 2. Skip duplicate right values.
 * 3. Move both pointers inward.
 *
 * This ensures that each distinct triplet is added once.
 *
 *
 * ============================================================
 * POINTER MOVEMENT EXAMPLE
 * ============================================================
 *
 * Sorted array:
 *
 * [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
 *
 * Fix i at the first -1.
 *
 * i = -1, left = -1, right = 3
 *
 * Sum = -1 + (-1) + 3 = 1
 *
 * Sum > 0:
 * The sum is too large.
 * Move right backward to try a smaller number.
 *
 *     right--
 *
 *
 * Next:
 *
 * i = -1, left = -1, right = 2
 *
 * Sum = -1 + (-1) + 2 = 0
 *
 * We found:
 *
 *     [-1, -1, 2]
 *
 * Add the triplet to the result.
 *
 * Now skip duplicate left and right values.
 * Then move both pointers inward.
 *
 * If the next outer-loop iteration selects another -1,
 * the outer duplicate check skips it because the same
 * first value has already been processed.
 *
 *
 * ============================================================
 * IMPLEMENTATION
 * ============================================================
 */

public class ThreeSum {

    public static void main(String[] args) {

//        int[] nums = {-1, 0, 2, 0, -1, -1, 3, 2, 0, 1};
        int[] nums = {-1,0,1,2,-1,-4};
        System.out.println(findThreeSum(nums));
    }

    static List<List<Integer>> findThreeSum(int[] nums) {

        // STEP 1: Sort the array to use the Two Pointers
        // technique efficiently.
        Arrays.sort(nums);

        List<List<Integer>> result = new ArrayList<>();

        // After sorting:
        // [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
        //
        // The outer loop fixes the first number.
        // The two pointers find the remaining two numbers.
        for (int i = 0; i < nums.length - 2; i++) {

            /*
             * STEP 2: Skip duplicate first numbers.
             *
             * If the current value matches the previous value,
             * we have already searched for triplets starting
             * with this value.
             *
             * Skip it to avoid duplicate triplets.
             */
            if (i > 0 && nums[i] == nums[i - 1]) {
                continue;
            }

            /*
             * STEP 3: Initialize the two pointers.
             *
             * i     = Fixed first number
             * left  = Element immediately after i
             * right = Last element in the array
             *
             * Example:
             * [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
             *   i   left                    right
             */
            int left = i + 1;
            int right = nums.length - 1;

            // Continue until the two pointers meet.
            while (left < right) {

                int sum = nums[i] + nums[left] + nums[right];

                /*
                 * CASE 1: SUM == 0
                 *
                 * We found a valid triplet.
                 * Add it to the result.
                 */
                if (sum == 0) {

                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));

                    /*
                     * STEP 4: Skip duplicate left values.
                     *
                     * If the next value is the same as the
                     * current left value, skip it because
                     * it could produce the same triplet.
                     */
                    while (left < right && nums[left] == nums[left + 1]) {
                        left++;
                    }

                    /*
                     * STEP 5: Skip duplicate right values.
                     *
                     * If the previous value is the same as
                     * the current right value, skip it.
                     */
                    while (left < right && nums[right] == nums[right - 1]) {
                        right--;
                    }

                    /*
                     * STEP 6: Move both pointers inward.
                     *
                     * We have already recorded this triplet.
                     * Search the remaining range for another
                     * distinct triplet.
                     */
                    left++;
                    right--;

                }

                /*
                 * CASE 2: SUM > 0
                 *
                 * Example:
                 * i = -1, left = -1, right = 3
                 *
                 * Sum = -1 + (-1) + 3 = 1
                 *
                 * The sum is too large.
                 * Since the array is sorted, decrease right
                 * to try a smaller number.
                 */
                else if (sum > 0) {

                    right--;

                }

                /*
                 * CASE 3: SUM < 0
                 *
                 * Example:
                 * i = -1, left = -1, right = 1
                 *
                 * Sum = -1 + (-1) + 1 = -1
                 *
                 * The sum is too small.
                 * Move left forward to try a larger number.
                 */
                else {

                    left++;

                }
            }
        }

        // Return all unique triplets.
        return result;
    }
}

/*
 * ============================================================
 * COMPLEXITY ANALYSIS
 * ============================================================
 *
 * Sorting:
 * O(n log n)
 *
 * Outer loop:
 * O(n)
 *
 * Inner Two Pointers loop:
 * O(n) for each outer-loop iteration
 *
 * Overall Time Complexity:
 * O(n log n) + O(n^2) = O(n^2)
 *
 * Auxiliary Space:
 * O(1) for the pointer variables, excluding sorting
 * implementation details and the output list.
 *
 * The output list itself requires additional space to
 * store the triplets found.
 */






































//
//
///*
//15. 3Sum
//Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0.
//
//Notice that the solution set must not contain duplicate triplets.
//Example 1:
//Input: nums = [-1,0,1,2,-1,-4]
//Output: [[-1,-1,2],[-1,0,1]]
//Explanation:
//nums[0] + nums[1] + nums[2] = (-1) + 0 + 1 = 0.
//nums[1] + nums[2] + nums[4] = 0 + 1 + (-1) = 0.
//nums[0] + nums[3] + nums[4] = (-1) + 2 + (-1) = 0.
//The distinct triplets are [-1,0,1] and [-1,-1,2].
//Notice that the order of the output and the order of the triplets does not matter.
//
//Example 2:
//Input: nums = [0,1,1]
//Output: []
//Explanation: The only possible triplet does not sum up to 0.
//
//Example 3:
//Input: nums = [0,0,0]
//Output: [[0,0,0]]
//Explanation: The only possible triplet sums up to 0.
//
//Constraints:
//3 <= nums.length <= 3000
//    - 3 * 10^3, so if we write the code in O(N^2) it will be 3*10^6, if O(n^3), it will be 10^9 which is not allowed - n cube is not allowed
//
//-10^5 <= nums[i] <= 10^5 -> integer value doesn't store value more than 10^9, so we can store and handle in Integer
//===================================================================================================================
//[-1,-1,-1,0,0,0,1,2,2,3]
//BRUTE FORCE:
//
//for(int i =0; i< n-2; i++){
//    for(int j=i+1; j<n-1;j++{
//        for(int k=j+1;k<n;k++){
//            sum = nums[i]+nums[j]+nums[k]
//            ..........
//we will use 3 loops which is O(N^3) and the constraint is 3 * 10^3 and for this solution it will be 27 * 10^9
//So, we need an optimized solution, we have 4 approaches
//
//1. Two Pointer
//2. Sliding Window - when we need continuous sub array
//3. Prefix Sum - continuous summation
//4. Kadane's Algorithm - In case of sliding window which has negative numbers
//
//2,3,4 will fail here, because we need three different pointers
//
//So we will use two pointers - we need 3 pointers so how can we apply the two pointers?
//It means we need to use two pointers concept here. We will move 1 point, rest two points we won't move in different for loops, we will cover with while loop
//
//for Two pointer the array should be sorted, so when we receive unsorted array, we have to sort it.
//*/
//
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//public class ThreeSum {
//    static void main(String[] args) {
//
//        int[] nums = {-1,0,2,0,-1,-1,3,2,0,1};
//
//        System.out.println(findThreeSum(nums));
//
//    }
//
//
//    static List<List<Integer>> findThreeSum(int[] nums){
//        // we will sort the array to use two pointer
//        Arrays.sort(nums);
//
//        List<List<Integer>> result = new ArrayList<>();
////        [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
////          i   l                        r
//        for(int i = 0; i<nums.length-2; i++){
//            // if current value of i matches the previous value, for that we already calculated the triplate so skip it
//            if (i > 0 && nums[i] == nums[i-1])
//                continue;
//            //        [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
//            //                     i   l             r
//            int left = i+1, right = nums.length - 1;
//            while (left < right){
//                int sum = nums[i] + nums[left] + nums[right];
//
//                if (sum == 0){
//                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));
///*
//Till this, the code is not enough to work, NO, the question asked to remove the duplicate triplate
//                [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
//                      i   l                 r
//    [-1,-1,2] after the 1st triplate, i = 1, j=2, r=2, so again [-1,-1,2] will come.
//    1. With a call to -1 and with l,r we found -1,-1,2 equal to zero now in the second iteration if we again put
//    the i equal to -1 then the l,r might make the duplicate element again.
//
//    2. When we move i, if it already matches the previous value, it means we already calculated the triplet earlier, so move ahead.
//    [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
//    i--skip----->i  l  r<--skip-r
//*/
//                    while (left < right && nums[left] == nums[left+1])
//                        left++;
//                    while (left < right && nums[right] == nums[right-1])
//                        right--;
////                  [-1, -1, -1, 0, 0, 0, 1, 2, 2, 3]
////                    i       l              r
////  when l comes to -1, we will check the l == l+1, no so it will stop, we move to one more point ahead, similary for right
//                    left++;
//                    right--;
//                } else if (sum > 0) {
//                // i=-1, l=-1, r=3 = 1 => s = 1 > 0, so here we need smaller number so reduce r--
//                    right--;
//                } else {
//                    // i = -1, l=-1, r=1 => s = -1 <0, so we need bigger number so left++
//                    left++;
//                }
//            }
//        }
//        return result;
//    }
//}
//
