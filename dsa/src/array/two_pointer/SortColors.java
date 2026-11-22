package array.two_pointer;

/*
75. Sort Colors

You are given an array nums with n objects colored red, white, or blue, sort them in-place so that objects of the same color are adjacent, with the colors in the order red, white, and blue.
We will use the integers 0, 1, and 2 to represent the color red, white, and blue, respectively.
You must solve this problem without using the library's sort function.

Example 1:
Input: nums = [2,0,2,1,1,0]
Output: [0,0,1,1,2,2]
Explanation:
The array has two 0s, two 1s, and two 2s. Sorting them in-place places all 0s first, then all 1s, then all 2s.

Example 2:
Input: nums = [2,0,1]
Output: [0,1,2]
Explanation:
The array has one each of 0, 1, and 2, arranged in-place in the order 0, 1, 2.

Constraints:
n == nums.length
1 <= n <= 300
nums[i] is either 0, 1, or 2.
Follow up: Could you come up with a one-pass algorithm using only constant extra space?
*/

import java.util.Arrays;

public class SortColors {
    static void main(String[] args) {
        int[] nums = {1, 1, 0, 2, 0, 1, 2, 0 ,2};

//        for(int i=0; i<nums.length-1;i++){
//            for (int j = i+1; j<nums.length;j++){
//                if (nums[i] > nums[j]){
//                    int temp = nums[i];
//                    nums[i] = nums[j];
//                    nums[j] = temp;
//                }
//            }
//        }
//        System.out.println(Arrays.toString(nums));
        System.out.println(Arrays.toString(sortColorsOptimal(nums)));
    }

    static int[] sortColorsOptimal(int[] nums){
        // Dutch National Flag Algorithm


        // 1,   1, 0, 2, 0, 1, 2, 0 ,2
        // l,m                       h
        /*
        * 0 to low -1   -> 0s
        * low to mid-1  -> 1s
        * high+1 to n-1 -> 2s
        who will take care of what elements:
        - low says from "0 to low-1", I'll take care of all   0s
        - mid says from "low to mid-1", I'll take care of all 1s
        - high says from "high+1 to n-1", I'll take all       2s
        from this definition:
                               high,  high+1
        0 0  0      1     1     1      2     2    2
            low    low-1      mid-1   mid        n-1

        - this mid and high will cross each other so until then the condition, while loop will keep on running
        - while(mid <= high) till equal it run, then only they will cross each other

        - mid will be the main party here. It will decide what is the number there
        - when me to find 0 it will pass too low. Low will also increment one point and mid too.
        - if mid finds 1 it will keep it with itself and move alone,
        - if 2, pass too high,
        *
        *
        *
        * * */

        int n = nums.length;
        int low = 0, mid = 0, high = n-1;

        while(mid <= high){
            if(nums[mid] == 0){
                // 1, 1,  0,  2, 0, 1, 2, 0 ,2
                //        mid -  this 0 should be given to low, whatever present at low, given to mid
                nums[mid] = nums[low];
                nums[low] = 0;
                // after swapping and according to the definition, low should move ahead
                low++;
                mid++;

                //     0,   1,   1,   2,   0, 1, 2, 0 ,2
                //          low      mid

                // Mid says from 0 to mid-1 it is sorted. High says from N -1 to wherever high is it sorted.
                // Then what is the unsorted part? MID to HIGH

            } else if (nums[mid] == 1) {
                mid++;
            } else {
                nums[mid] = nums[high];
                nums[high] = 2;
                high--;
            }
        }
        return nums;
    }
}
