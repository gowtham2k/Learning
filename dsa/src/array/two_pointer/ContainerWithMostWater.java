package array.two_pointer;

import java.util.Map;

/**
 11. Container With Most Water
 You are given an integer array height of length n. There are n vertical lines drawn such that the two endpoints of the ith line are (i, 0) and (i, height[i]).

 Find two lines that together with the x-axis form a container, such that the container contains the most water.

 Return the maximum amount of water a container can store.

 Notice that you may not slant the container.

 Input: height = [1,8,6,2,5,4,8,3,7]
 Output: 49
 Explanation: The above vertical lines are represented by array [1,8,6,2,5,4,8,3,7]. In this case, the max area of water (blue section) the container can contain is 49.
  */

public class ContainerWithMostWater {
    public static void main(String[] args) {
        int[] arr = {1,8,6,2,5,4,8,3,7};

        System.out.println(containerMaxArea(arr));
    }

    public static int containerMaxArea(int[] arr){
        int n = arr.length;
        int left = 0;
        int right = n-1;
        int maxArea = 0;
        while(left < right){
            int height = Math.min(arr[left], arr[right]);
            int width = right - left;
            int area = height * width;
            maxArea = Math.max(maxArea, area);

            if (arr[left] <= arr[right]){
                left++;
            } else {
                right--;
            }
        }
        return maxArea;
    }
}

/*
Which pointer should we move?

We move the smaller height, which is 1.

Why?

Because the water level is determined by the smaller wall.

Even if we move the right pointer and find a bigger height, the left wall is still only 1.

For example:
- Current heights: 1 and 7
- Move right to index 7: heights become 1 and 3.
- Area = 1 × 7 = 7.
The area cannot improve because the limiting height is still 1, and the width has decreased.

But if we move the left pointer, we might find a bigger height!

For example:
- Move left to index 1.
- Heights become 8 and 7.
- Area = 7 × 7 = 49.
Now we have a much bigger area!
* */
