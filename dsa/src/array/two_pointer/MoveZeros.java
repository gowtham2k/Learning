package array.two_pointer;

/*
Given an integer array nums, move all 0's to the end of it while maintaining the relative order of the non-zero elements.

Note that you must do this in-place without making a copy of the array.
Example 1:
Input: nums = [0,1,0,3,12]
Output: [1,3,12,0,0]

Example 2:
Input: nums = [0]
Output: [0]

Constraints:
1 <= nums.length <= 104
-231 <= nums[i] <= 231 - 1

Follow up: Could you minimize the total number of operations done?
*  */

import java.util.ArrayList;
import java.util.Arrays;

public class MoveZeros {
    static void main(String[] args) {
        int[] nums = {0, 1, 0, 3, 12};

        ArrayList<Integer> numArr = new ArrayList<>();
        int j =0;
        for(int i = 0; i<nums.length; i++){
            if (nums[i] != 0 ){
                numArr.add(nums[i]);
            } else {
                j++;
            }
        }
        while(j>0) {
            numArr.add(0);
            j--;
        }
        System.out.println(numArr);

    }
}
