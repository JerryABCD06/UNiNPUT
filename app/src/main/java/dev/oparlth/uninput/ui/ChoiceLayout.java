package dev.oparlth.uninput.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/**
 * A settings choice row that keeps every button in a row at the same height
 * and falls back to fewer columns when localized labels no longer fit on one
 * line. Two buttons may stack; three/four buttons may become two rows.
 */
public final class ChoiceLayout extends ViewGroup {

    private int horizontalGap;
    private int verticalGap;
    private int columns = 1;
    private int cellWidth;
    private int[] rowHeights = new int[0];
    private int measuredHeight;

    public ChoiceLayout(Context context) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);
    }

    public void setSpacing(int horizontal, int vertical) {
        horizontalGap = Math.max(0, horizontal);
        verticalGap = Math.max(0, vertical);
        requestLayout();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int widthMode = MeasureSpec.getMode(widthMeasureSpec);
        final int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        final int available = Math.max(0, widthSize - getPaddingLeft() - getPaddingRight());
        final int count = visibleChildCount();
        if (count == 0) {
            columns = 1;
            measuredHeight = getPaddingTop() + getPaddingBottom();
            setMeasuredDimension(resolveSize(getSuggestedMinimumWidth(), widthMeasureSpec),
                    resolveSize(measuredHeight, heightMeasureSpec));
            return;
        }

        // Natural width decides whether the labels can share a row. We only
        // try the full count, then balanced two-column rows, then one column.
        final int[] desired = new int[count];
        int index = 0;
        for (int i = 0; i < getChildCount(); i++) {
            final View child = getChildAt(i);
            if (child.getVisibility() == GONE) {
                continue;
            }
            child.measure(MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED),
                    MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
            desired[index++] = child.getMeasuredWidth();
        }

        final int[] candidates = count <= 2
                ? new int[]{count, 1}
                : new int[]{count, 2, 1};
        columns = 1;
        for (int candidate : candidates) {
            if (candidate > count) {
                continue;
            }
            final int candidateCell = Math.max(1,
                    (available - horizontalGap * (candidate - 1)) / candidate);
            boolean fits = true;
            for (int i = 0; i < count; i++) {
                if (desired[i] > candidateCell) {
                    fits = false;
                    break;
                }
            }
            if (fits) {
                columns = candidate;
                cellWidth = candidateCell;
                break;
            }
        }
        if (columns == 1) {
            cellWidth = available;
        }

        final int rowCount = (count + columns - 1) / columns;
        rowHeights = new int[rowCount];
        measuredHeight = getPaddingTop() + getPaddingBottom()
                + verticalGap * Math.max(0, rowCount - 1);

        index = 0;
        for (int row = 0; row < rowCount; row++) {
            int rowHeight = 0;
            for (int col = 0; col < columns && index < count; col++, index++) {
                final View child = visibleChildAt(index);
                child.measure(MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
            }
            rowHeights[row] = rowHeight;
            measuredHeight += rowHeight;
        }

        // Re-measure with the final equal row height so the KeycapDrawable
        // fills the full button, not just the text's wrap_content box.
        index = 0;
        for (int row = 0; row < rowCount; row++) {
            for (int col = 0; col < columns && index < count; col++, index++) {
                final View child = visibleChildAt(index);
                child.measure(MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(rowHeights[row], MeasureSpec.EXACTLY));
            }
        }

        final int desiredWidth = available + getPaddingLeft() + getPaddingRight();
        setMeasuredDimension(
                widthMode == MeasureSpec.UNSPECIFIED ? desiredWidth : resolveSize(desiredWidth, widthMeasureSpec),
                resolveSize(measuredHeight, heightMeasureSpec));
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        final int count = visibleChildCount();
        if (count == 0) {
            return;
        }
        final int rowCount = (count + columns - 1) / columns;
        int index = 0;
        int top = getPaddingTop();
        for (int row = 0; row < rowCount; row++) {
            int left = getPaddingLeft();
            for (int col = 0; col < columns && index < count; col++, index++) {
                final View child = visibleChildAt(index);
                child.layout(left, top, left + cellWidth, top + rowHeights[row]);
                left += cellWidth + horizontalGap;
            }
            top += rowHeights[row] + verticalGap;
        }
    }

    private int visibleChildCount() {
        int count = 0;
        for (int i = 0; i < getChildCount(); i++) {
            if (getChildAt(i).getVisibility() != GONE) {
                count++;
            }
        }
        return count;
    }

    private View visibleChildAt(int visibleIndex) {
        int index = 0;
        for (int i = 0; i < getChildCount(); i++) {
            final View child = getChildAt(i);
            if (child.getVisibility() != GONE) {
                if (index == visibleIndex) {
                    return child;
                }
                index++;
            }
        }
        throw new IndexOutOfBoundsException("choice child " + visibleIndex);
    }
}
