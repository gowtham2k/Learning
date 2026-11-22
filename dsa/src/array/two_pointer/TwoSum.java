package array.two_pointer;

/* 167. Two Sum II - Input Array Is Sorted

You are given a 1-indexed array of integers numbers that is already sorted in non-decreasing order.
Find two numbers such that they add up to a specific target number. Let these two numbers be numbers[index1] and numbers[index2] where 1 <= index1 < index2 <= numbers.length.
Return the indices of the two numbers index1 and index2 as an integer array [index1, index2] of length 2.

The tests are generated such that there is exactly one solution. You may not use the same element twice. Your solution must use only constant extra space.

Example 1:

Input: numbers = [2,7,11,15], target = 9
Output: [1,2]
Explanation: The sum of 2 and 7 is 9. Therefore, index1 = 1, index2 = 2. We return [1, 2].
Example 2:

Input: numbers = [2,3,4], target = 6
Output: [1,3]
Explanation: The sum of 2 and 4 is 6. Therefore index1 = 1, index2 = 3. We return [1, 3].
Example 3:

Input: numbers = [-1,0], target = -1
Output: [1,2]
Explanation: The sum of -1 and 0 is -1. Therefore index1 = 1, index2 = 2. We return [1, 2].


Constraints:

2 <= numbers.length <= 3 * 104
-1000 <= numbers[i] <= 1000
numbers is sorted in non-decreasing order.
-1000 <= target <= 1000
The tests are generated such that there is exactly one solution.*/

import java.util.Arrays;

public class TwoSum {
    static void main(String[] args) {
        int[] numbers = {2,7,11,15};
        int target = 9;
//        System.out.println(Arrays.toString(twoSum(numbers, target)));
        System.out.println(Arrays.toString(twoSumUsingTwoPointers(numbers, target)));
    }

    // brute force approach
    static int[] twoSum(int[] numbers, int target){

        for (int i = 0; i < numbers.length -1; i++){
            for (int j = i+1; j < numbers.length; j++){
                if (numbers[i] + numbers [j] == target){
                    return new int[] {i + 1, j + 1 };
                }
            }
        }

        return new int[] {-1,-1};

    }

    /*
    * this is only allowed when the array is sorted, when the array is not sorted and the time complexity or constraint is very small
    * such that we can go with larger number in that case we will sort that first and then apply the two pointer approach or else
    * if we are not allowed to sort it we will use hash map concept then*/
    static int[] twoSumUsingTwoPointers(int[] numbers, int target){

        int left = 0;
        int right = numbers.length-1;

        while (left < right) {
            if ((numbers[left] + numbers[right]) == target){
                return new int[] {left + 1, right + 1};
            }
            else if ((numbers[left] + numbers[right]) > target) { // if the sum is higher than target, we need to add a small number and check, so move the right pointer to the value previous to it
                right--;
            }
            else if ((numbers[left] + numbers[right]) < target) {// if the sum is lesser than target, we need to add a larger number and check, so move the left pointer to next value
                left++;
            } else {
                return new int[] {-1, -1};
            }
        }
        return new int[] {-1, -1};
        }
}
