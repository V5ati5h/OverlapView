package dev.v5ati5h.overlap;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;

import com.google.appinventor.components.annotations.Extension;
import com.google.appinventor.components.annotations.SimpleEvent;
import com.google.appinventor.components.annotations.SimpleFunction;
import com.google.appinventor.components.annotations.SimpleProperty;
import com.google.appinventor.components.runtime.AndroidNonvisibleComponent;
import com.google.appinventor.components.runtime.AndroidViewComponent;
import com.google.appinventor.components.runtime.ComponentContainer;
import com.google.appinventor.components.runtime.EventDispatcher;
import com.google.appinventor.components.runtime.util.ErrorMessages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * OverlapView - create overlying/overlapping layouts in MIT App Inventor.
 *
 * <p>This is the unified, Rush-built continuation of the original Overlap /
 * Overlapp / RePosition extension. All original block names and signatures are
 * preserved, including the original gravity properties.</p>
 *
 * <p>Fixes and additions:</p>
 * <ul>
 *   <li>Works with ScrollArrangement / VerticalScrollArrangement /
 *       HorizontalScrollArrangement containers (no more
 *       "ScrollView can host only one direct child").</li>
 *   <li>Gracefully reports invalid containers (for example Canvas) instead of
 *       crashing the app.</li>
 *   <li>Robust margin parsing ({@code "8"}, {@code "8, 4"},
 *       {@code "left, top, right, bottom"}, with or without brackets).</li>
 *   <li>Backdrop/dim blocks for darkening content behind overlays.</li>
 *   <li>Overlay removal, clear, bring-to-front and send-to-back helpers.</li>
 * </ul>
 */
@Extension(
        icon = "icon.png",
        description = "OverlapView by Satish Vishwakarma (V5ati5h). Create overlapping layouts, "
                + "floating layers and popups. Use MainContainer + AddLayer inside a "
                + "layout to stack layers, or Overlap to place any component over a container. "
                + "Supports ScrollArrangement containers, dim backdrops, positioning and Z-order. "
                + "Extension by [v5ati5h](https://github.com/V5ati5h) - "
                + "[YouTube](https://www.youtube.com/@V5ati5h) - "
)
public class Overlap extends AndroidNonvisibleComponent {

    private static final String TAG = "OverlapView";
    private static final String COMPONENT_NAME = "OverlapView";

    private static final int ERROR_INVALID_CONTAINER = 1;
    private static final int ERROR_INVALID_MARGIN = 2;
    private static final int ERROR_MISSING_MAIN_CONTAINER = 3;
    private static final int ERROR_OPERATION_FAILED = 4;

    private final Context context;
    private final float density;

    /** Root of the layer stack created by MainContainer. */
    private RelativeLayout RLayout;

    /** ScrollView-based arrangements are wrapped in a FrameLayout so overlays can float above them. */
    private final WeakHashMap<View, FrameLayout> scrollHosts = new WeakHashMap<>();

    /** Layout/component view passed to Overlap -> the FrameLayout wrapper created around it. */
    private final WeakHashMap<View, FrameLayout> overlayWrappers = new WeakHashMap<>();

    /** Layout/component view passed to AddLayer -> the LinearLayout layer holding it. */
    private final WeakHashMap<View, LinearLayout> layerContainers = new WeakHashMap<>();

    /** Overlay host ViewGroup -> backdrop view. */
    private final WeakHashMap<View, View> backdrops = new WeakHashMap<>();

    /** Views for which SetLayerIndex was called, so GetLayerIndex can return the right value. */
    private final WeakHashMap<View, Boolean> zIndexedViews = new WeakHashMap<>();

    /** Views owned by this extension that should stay above backdrops. */
    private final Set<View> overlayRoots = Collections.newSetFromMap(new WeakHashMap<View, Boolean>());

    public Overlap(ComponentContainer container) {
        super(container.$form());
        this.context = container.$context() != null ? container.$context() : container.$form();
        float d = container.$form().deviceDensity();
        this.density = d > 0f ? d : 1f;
    }

    // ---------------------------------------------------------------------
    // Original blocks (Overlap.java / Overlapp.java)
    // ---------------------------------------------------------------------

    @SimpleFunction(description = "Places a component as an overlay inside a container (Arrangement, "
            + "ScrollArrangement, FrameLayout, etc.). 'margin' is in dp: \"8\" (all sides), "
            + "\"horizontal, vertical\" or \"left, top, right, bottom\". 'gravity' is a gravity "
            + "value such as the Center / TopCenter / ButtomRight properties.")
    public void Overlap(AndroidViewComponent container, AndroidViewComponent layout, String margin, int gravity) {
        View layoutView = viewOf(layout, "Overlap");
        if (layoutView == null) {
            return;
        }
        if (container == null) {
            reportError("Overlap", ERROR_INVALID_CONTAINER, "A container component is required.");
            return;
        }
        if (container == layout) {
            reportError("Overlap", ERROR_INVALID_CONTAINER,
                    "The container and the layout must be different components.");
            return;
        }
        double[] margins = parseMargins(margin, "Overlap");
        if (margins == null) {
            return;
        }

        View containerView = viewOf(container, "Overlap");
        if (containerView == null) {
            return;
        }
        ViewGroup target = resolveTarget(container, "Overlap", true);
        if (target == null) {
            return;
        }
        if (target == layoutView || isDescendantOf(target, layoutView)) {
            reportError("Overlap", ERROR_INVALID_CONTAINER,
                    "The container cannot be inside the overlay component.");
            return;
        }

        detachManagedView(layoutView);
        if (layoutView.getParent() instanceof ViewGroup) {
            ((ViewGroup) layoutView.getParent()).removeView(layoutView);
        }

        FrameLayout wrapper = new FrameLayout(context);
        wrapper.setClickable(false);
        wrapper.setFocusable(false);
        try {
            ViewGroup.LayoutParams origLp = layoutView.getLayoutParams();
            int childW = ViewGroup.LayoutParams.WRAP_CONTENT;
            int childH = ViewGroup.LayoutParams.WRAP_CONTENT;
            if (origLp != null) {
                childW = origLp.width;
                childH = origLp.height;
                if (origLp instanceof LinearLayout.LayoutParams) {
                    float weight = ((LinearLayout.LayoutParams) origLp).weight;
                    if (weight > 0f) {
                        if (childW == 0) {
                            childW = ViewGroup.LayoutParams.MATCH_PARENT;
                        }
                        if (childH == 0) {
                            childH = ViewGroup.LayoutParams.MATCH_PARENT;
                        }
                    }
                }
            }
            wrapper.addView(layoutView, new FrameLayout.LayoutParams(childW, childH));
            int wrapperW = childW == ViewGroup.LayoutParams.MATCH_PARENT
                    ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            int wrapperH = childH == ViewGroup.LayoutParams.MATCH_PARENT
                    ? ViewGroup.LayoutParams.MATCH_PARENT : ViewGroup.LayoutParams.WRAP_CONTENT;
            target.addView(wrapper, new ViewGroup.LayoutParams(wrapperW, wrapperH));
        } catch (Exception e) {
            reportError("Overlap", ERROR_OPERATION_FAILED,
                    "Could not place the overlay in this container: " + e.getMessage());
            return;
        }

        applyOverlayLayoutParams(wrapper, margins, gravity);
        overlayWrappers.put(layoutView, wrapper);
        overlayRoots.add(wrapper);
    }

    @SimpleFunction(description = "Creates a full-size overlay layer stack inside the given container "
            + "Arrangement. Call this once before AddLayer. Calling it again replaces the "
            + "old stack.")
    public void MainContainer(AndroidViewComponent mainLayout) {
        ViewGroup target = resolveTarget(mainLayout, "MainContainer", true);
        if (target == null) {
            return;
        }

        if (RLayout != null) {
            overlayRoots.remove(RLayout);
            if (RLayout.getParent() instanceof ViewGroup) {
                ((ViewGroup) RLayout.getParent()).removeView(RLayout);
            }
        }

        RLayout = new RelativeLayout(context);
        if (!addViewToTarget(target, RLayout,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, "MainContainer")) {
            RLayout = null;
            return;
        }
        overlayRoots.add(RLayout);
    }

    @SimpleFunction(description = "Adds a component as a new layer to the stack created by MainContainer. "
            + "'margins' is in dp, 'gravity' positions the layer, and 'index' is the layer index/id "
            + "returned by GetLayerIndex.")
    public void AddLayer(AndroidViewComponent component, String margins, int gravity, int index) {
        addLayerInternal(component, margins, gravity, index, "AddLayer");
    }

    @SimpleFunction(description = "Returns the layer index of a component. For layers added with "
            + "AddLayer this is the id/index set on the view. If SetLayerIndex was used, "
            + "returns the Z layer index instead. Use GetViewId or GetZIndex for an explicit value.")
    public int GetLayerIndex(AndroidViewComponent component) {
        View view = viewOf(component, "GetLayerIndex");
        if (view == null) {
            return 0;
        }
        if (zIndexedViews.containsKey(view)) {
            return (int) view.getTranslationZ();
        }
        return view.getId();
    }

    // ---------------------------------------------------------------------
    // Original positioning blocks (RePosition.java)
    // ---------------------------------------------------------------------

    @SimpleFunction(description = "Places a component directly below another component with the given "
            + "spacing in dp.")
    public void AddBelow(AndroidViewComponent component, AndroidViewComponent anchor, int spacing) {
        View view = viewOf(component, "AddBelow");
        View anchorView = viewOf(anchor, "AddBelow");
        if (view == null || anchorView == null) {
            return;
        }
        setPositionInternal(component, getLeftInternal(anchorView), getBottomInternal(anchorView) + spacing,
                "AddBelow");
    }

    @SimpleFunction(description = "Places a component directly to the right of another component with "
            + "the given spacing in dp.")
    public void AddNextTo(AndroidViewComponent component, AndroidViewComponent anchor, int spacing) {
        View view = viewOf(component, "AddNextTo");
        View anchorView = viewOf(anchor, "AddNextTo");
        if (view == null || anchorView == null) {
            return;
        }
        setPositionInternal(component, getRightInternal(anchorView) + spacing, getTopInternal(anchorView),
                "AddNextTo");
    }

    @SimpleFunction(description = "Returns the bottom edge position of a component in dp.")
    public int GetBottom(AndroidViewComponent component) {
        View view = viewOf(component, "GetBottom");
        return view == null ? 0 : getBottomInternal(view);
    }

    @SimpleFunction(description = "Returns the left edge position of a component in dp.")
    public int GetLeft(AndroidViewComponent component) {
        View view = viewOf(component, "GetLeft");
        return view == null ? 0 : getLeftInternal(view);
    }

    @SimpleFunction(description = "Returns the right edge position of a component in dp.")
    public int GetRight(AndroidViewComponent component) {
        View view = viewOf(component, "GetRight");
        return view == null ? 0 : getRightInternal(view);
    }

    @SimpleFunction(description = "Returns the top edge position of a component in dp.")
    public int GetTop(AndroidViewComponent component) {
        View view = viewOf(component, "GetTop");
        return view == null ? 0 : getTopInternal(view);
    }

    @SimpleFunction(description = "Sets the Z layer index (elevation / translationZ) of a component. "
            + "Higher values are drawn above lower values.")
    public void SetLayerIndex(AndroidViewComponent component, int index) {
        View view = viewOf(component, "SetLayerIndex");
        if (view == null) {
            return;
        }
        float z = (float) index;
        view.setTranslationZ(z);
        zIndexedViews.put(view, Boolean.TRUE);
        View root = managedRoot(view);
        if (root != view) {
            root.setTranslationZ(z);
            zIndexedViews.put(root, Boolean.TRUE);
        }
    }

    @SimpleFunction(description = "Sets the position of a component using X and Y coordinates in dp.")
    public void SetPosition(AndroidViewComponent component, int x, int y) {
        setPositionInternal(component, x, y, "SetPosition");
    }

    // ---------------------------------------------------------------------
    // New helper blocks
    // ---------------------------------------------------------------------

    @SimpleFunction(description = "Removes an overlay created with Overlap and returns true if it was "
            + "removed. The component itself is detached and can be shown again with Overlap.")
    public boolean RemoveOverlap(AndroidViewComponent layout) {
        View view = viewOf(layout, "RemoveOverlap");
        if (view == null) {
            return false;
        }
        FrameLayout wrapper = overlayWrappers.remove(view);
        if (wrapper == null) {
            return false;
        }
        overlayRoots.remove(wrapper);
        if (wrapper.getParent() instanceof ViewGroup) {
            ((ViewGroup) wrapper.getParent()).removeView(wrapper);
        }
        if (view.getParent() == wrapper) {
            wrapper.removeView(view);
        }
        return true;
    }

    @SimpleFunction(description = "Removes every Overlap popup added to the given container and returns "
            + "how many were removed. Layers created with MainContainer / AddLayer are not affected.")
    public int ClearOverlays(AndroidViewComponent container) {
        ViewGroup target = resolveTarget(container, "ClearOverlays", false);
        if (target == null) {
            return 0;
        }
        int count = 0;
        List<View> keys = new ArrayList<>(overlayWrappers.keySet());
        for (View key : keys) {
            FrameLayout wrapper = overlayWrappers.get(key);
            if (wrapper == null) {
                overlayWrappers.remove(key);
                continue;
            }
            if (wrapper.getParent() == target) {
                target.removeView(wrapper);
                if (key.getParent() == wrapper) {
                    wrapper.removeView(key);
                }
                overlayWrappers.remove(key);
                overlayRoots.remove(wrapper);
                count++;
            }
        }
        return count;
    }

    @SimpleFunction(description = "Brings a component (or the layer/overlay containing it) to the front "
            + "of its parent so it is drawn on top and can receive touches.")
    public void BringToFront(AndroidViewComponent component) {
        View view = viewOf(component, "BringToFront");
        if (view == null) {
            return;
        }
        View root = managedRoot(view);
        if (root.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) root.getParent();
            root.bringToFront();
            parent.requestLayout();
        }
    }

    @SimpleFunction(description = "Sends a component (or the layer/overlay containing it) to the back "
            + "of its parent so it is drawn behind its siblings.")
    public void SendToBack(AndroidViewComponent component) {
        View view = viewOf(component, "SendToBack");
        if (view == null) {
            return;
        }
        View root = managedRoot(view);
        if (root.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) root.getParent();
            ViewGroup.LayoutParams lp = root.getLayoutParams();
            parent.removeView(root);
            if (lp != null) {
                parent.addView(root, 0, lp);
            } else {
                parent.addView(root, 0);
            }
            parent.requestLayout();
        }
    }

    @SimpleFunction(description = "Dims everything behind overlays in the container with a black "
            + "backdrop and blocks touches to the content underneath. Use ShowBackdrop for a custom "
            + "colour or non-blocking dim, and RemoveBackdrop to clear it.")
    public void DimBackground(AndroidViewComponent container, int opacityPercent) {
        ShowBackdrop(container, Color.BLACK, opacityPercent, true);
    }

    @SimpleFunction(description = "Shows a full-size backdrop behind overlays in the container. "
            + "'color' is an App Inventor colour, 'opacityPercent' is 0-100, and 'blockTouches' "
            + "determines whether taps on the backdrop are consumed (and fire BackdropClicked) "
            + "instead of reaching the content below.")
    public void ShowBackdrop(AndroidViewComponent container, int color, int opacityPercent, boolean blockTouches) {
        ViewGroup target = resolveTarget(container, "ShowBackdrop", true);
        if (target == null) {
            return;
        }
        int opacity = Math.max(0, Math.min(100, opacityPercent));
        if (opacity == 0) {
            RemoveBackdrop(container);
            return;
        }
        int alpha = Math.round(opacity * 255f / 100f);
        int scrimColor = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));

        View scrim = backdrops.get(target);
        if (scrim != null && scrim.getParent() != target) {
            if (scrim.getParent() instanceof ViewGroup) {
                ((ViewGroup) scrim.getParent()).removeView(scrim);
            }
            scrim = null;
        }

        if (scrim == null) {
            scrim = new View(context);
            scrim.setFocusable(false);
            int insertAt = firstOverlayIndex(target);
            try {
                // addView(view, index, params) requires index <= childCount.
                if (insertAt < 0 || insertAt > target.getChildCount()) {
                    insertAt = target.getChildCount();
                }
                target.addView(scrim, insertAt, new ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } catch (Exception e) {
                reportError("ShowBackdrop", ERROR_OPERATION_FAILED,
                        "Could not add the backdrop to this container: " + e.getMessage());
                return;
            }
            backdrops.put(target, scrim);
        }

        scrim.setBackgroundColor(scrimColor);
        if (blockTouches) {
            scrim.setClickable(true);
            scrim.setOnClickListener(v -> BackdropClicked(container));
        } else {
            scrim.setClickable(false);
            scrim.setOnClickListener(null);
        }
    }

    @SimpleFunction(description = "Removes the backdrop added by DimBackground / ShowBackdrop from the "
            + "container. Returns true if a backdrop was removed.")
    public boolean RemoveBackdrop(AndroidViewComponent container) {
        if (container == null) {
            reportError("RemoveBackdrop", ERROR_INVALID_CONTAINER, "A container component is required.");
            return false;
        }
        View containerView = viewOf(container, "RemoveBackdrop");
        if (containerView == null) {
            return false;
        }
        ViewGroup target = resolveTarget(container, "RemoveBackdrop", false);
        if (target == null) {
            return false;
        }
        View scrim = backdrops.remove(target);
        if (scrim == null) {
            return false;
        }
        if (scrim.getParent() instanceof ViewGroup) {
            ((ViewGroup) scrim.getParent()).removeView(scrim);
        }
        return true;
    }

    @SimpleFunction(description = "Returns the explicit Z layer index of a component (translationZ).")
    public int GetZIndex(AndroidViewComponent component) {
        View view = viewOf(component, "GetZIndex");
        return view == null ? 0 : (int) view.getTranslationZ();
    }

    @SimpleFunction(description = "Returns the Android view id of a component's view. For layers added "
            + "with AddLayer this is the index passed to that block.")
    public int GetViewId(AndroidViewComponent component) {
        View view = viewOf(component, "GetViewId");
        return view == null ? 0 : view.getId();
    }

    @SimpleEvent(description = "Fired when the user taps a blocking backdrop shown with ShowBackdrop "
            + "or DimBackground. 'container' is the container the backdrop belongs to.")
    public void BackdropClicked(AndroidViewComponent container) {
        EventDispatcher.dispatchEvent(this, "BackdropClicked", container);
    }

    // ---------------------------------------------------------------------
    // Original gravity properties (kept exactly for compatibility)
    // ---------------------------------------------------------------------

    @SimpleProperty(description = "Gravity constant: bottom (80). Legacy spelling kept for compatibility.")
    public String Buttom() {
        return "80";
    }

    @SimpleProperty(description = "Gravity constant: bottom-center (81). Legacy spelling kept for compatibility.")
    public String ButtomCenter() {
        return "81";
    }

    @SimpleProperty(description = "Gravity constant: bottom-left (83). Legacy spelling kept for compatibility.")
    public String ButtomLeft() {
        return "83";
    }

    @SimpleProperty(description = "Gravity constant: bottom-right (85). Legacy spelling kept for compatibility.")
    public String ButtomRight() {
        return "85";
    }

    @SimpleProperty(description = "Gravity constant: center (17).")
    public String Center() {
        return "17";
    }

    @SimpleProperty(description = "Gravity constant: center-left (19).")
    public String CenterLeft() {
        return "19";
    }

    @SimpleProperty(description = "Gravity constant: center-right (21).")
    public String CenterRight() {
        return "21";
    }

    @SimpleProperty(description = "Gravity constant: end (8388613).")
    public String End() {
        return "8388613";
    }

    @SimpleProperty(description = "Gravity constant: left (3).")
    public String Left() {
        return "3";
    }

    @SimpleProperty(description = "Gravity constant: right (5).")
    public String Right() {
        return "5";
    }

    @SimpleProperty(description = "Gravity constant: start (8388611).")
    public String Start() {
        return "8388611";
    }

    @SimpleProperty(description = "Gravity constant: top (48).")
    public String Top() {
        return "48";
    }

    @SimpleProperty(description = "Gravity constant: top-center (49).")
    public String TopCenter() {
        return "49";
    }

    @SimpleProperty(description = "Gravity constant: top-left (51).")
    public String TopLeft() {
        return "51";
    }

    @SimpleProperty(description = "Gravity constant: top-right (53).")
    public String TopRight() {
        return "53";
    }

    // ---------------------------------------------------------------------
    // Correctly spelled gravity aliases
    // ---------------------------------------------------------------------

    @SimpleProperty(description = "Gravity constant: bottom (80).")
    public String Bottom() {
        return "80";
    }

    @SimpleProperty(description = "Gravity constant: bottom-center (81).")
    public String BottomCenter() {
        return "81";
    }

    @SimpleProperty(description = "Gravity constant: bottom-left (83).")
    public String BottomLeft() {
        return "83";
    }

    @SimpleProperty(description = "Gravity constant: bottom-right (85).")
    public String BottomRight() {
        return "85";
    }

    // ---------------------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------------------

    private void addLayerInternal(AndroidViewComponent component, String marginsText, int gravity, int index,
                                  String blockName) {
        if (RLayout == null) {
            reportError(blockName, ERROR_MISSING_MAIN_CONTAINER,
                    "Call MainContainer first to create the overlay layer stack.");
            return;
        }
        View layoutView = viewOf(component, blockName);
        if (layoutView == null) {
            return;
        }
        double[] margins = parseMargins(marginsText, blockName);
        if (margins == null) {
            return;
        }

        detachManagedView(layoutView);
        if (layoutView.getParent() instanceof ViewGroup) {
            ((ViewGroup) layoutView.getParent()).removeView(layoutView);
        }

        LinearLayout layer = new LinearLayout(context);
        layer.setOrientation(LinearLayout.VERTICAL);
        layer.setGravity(gravity);
        layer.setId(index);
        layoutView.setId(index);
        try {
            layer.addView(layoutView);
        } catch (Exception e) {
            reportError(blockName, ERROR_OPERATION_FAILED,
                    "Could not add this component to a layer: " + e.getMessage());
            return;
        }
        applyMarginsToView(layoutView, margins);

        if (!addViewToTarget(RLayout, layer,
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, blockName)) {
            return;
        }
        layerContainers.put(layoutView, layer);
    }

    /**
     * Finds (or creates, for scroll arrangements) the ViewGroup that overlays should
     * be attached to. Returns null and reports an error for unusable containers.
     */
    private ViewGroup resolveTarget(AndroidViewComponent container, String blockName, boolean createScrollHost) {
        if (container == null) {
            reportError(blockName, ERROR_INVALID_CONTAINER, "A container component is required.");
            return null;
        }
        View containerView;
        try {
            containerView = container.getView();
        } catch (Exception e) {
            reportError(blockName, ERROR_INVALID_CONTAINER,
                    "Could not read the container view: " + e.getMessage());
            return null;
        }
        if (containerView == null) {
            reportError(blockName, ERROR_INVALID_CONTAINER, "The container has no view.");
            return null;
        }

        FrameLayout existingHost = scrollHosts.get(containerView);
        if (existingHost != null) {
            return existingHost;
        }

        if (isScrollContainer(containerView)) {
            if (createScrollHost) {
                FrameLayout host = wrapScrollContainer((ViewGroup) containerView, blockName);
                if (host != null) {
                    return host;
                }
            }
            ViewGroup fallback = scrollContentParent((ViewGroup) containerView);
            if (fallback != null) {
                return fallback;
            }
            reportError(blockName, ERROR_INVALID_CONTAINER,
                    "This scroll arrangement has no usable content view for overlays.");
            return null;
        }

        if (containerView instanceof ViewGroup) {
            return (ViewGroup) containerView;
        }

        reportError(blockName, ERROR_INVALID_CONTAINER,
                "The container must be a layout/arrangement (VerticalArrangement, "
                        + "VerticalScrollArrangement, HorizontalArrangement, TableArrangement, etc.). "
                        + "Canvas and other non-container components cannot hold overlays.");
        return null;
    }

    private boolean isScrollContainer(View view) {
        return view instanceof ScrollView || view instanceof HorizontalScrollView;
    }

    /**
     * Wraps a ScrollView/HorizontalScrollView in a FrameLayout host so overlay views can
     * be stacked on top of it without adding a second direct child to the ScrollView.
     * The host takes the ScrollView's place and LayoutParams in the parent.
     */
    private FrameLayout wrapScrollContainer(ViewGroup scroll, String blockName) {
        ViewParent parent = scroll.getParent();
        if (!(parent instanceof ViewGroup)) {
            return null;
        }
        ViewGroup parentGroup = (ViewGroup) parent;
        int index = parentGroup.indexOfChild(scroll);
        if (index < 0) {
            return null;
        }
        ViewGroup.LayoutParams originalLp = scroll.getLayoutParams();
        try {
            parentGroup.removeView(scroll);
            FrameLayout host = new FrameLayout(context);
            scroll.setLayoutParams(new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            host.addView(scroll);
            if (originalLp != null) {
                parentGroup.addView(host, index, originalLp);
            } else {
                parentGroup.addView(host, index);
            }
            scrollHosts.put(scroll, host);
            return host;
        } catch (Exception e) {
            Log.w(TAG, "Could not wrap scroll container for " + blockName, e);
            reportError(blockName, ERROR_OPERATION_FAILED,
                    "Could not prepare this scroll arrangement for overlays: " + e.getMessage());
            return null;
        }
    }

    private ViewGroup scrollContentParent(ViewGroup scroll) {
        if (scroll.getChildCount() == 0) {
            return scroll;
        }
        View first = scroll.getChildAt(0);
        return first instanceof ViewGroup ? (ViewGroup) first : null;
    }

    private boolean addViewToTarget(ViewGroup target, View view, int width, int height,
                                    String blockName) {
        if (view.getParent() instanceof ViewGroup) {
            ((ViewGroup) view.getParent()).removeView(view);
        }
        try {
            target.addView(view, new ViewGroup.LayoutParams(width, height));
            return true;
        } catch (Exception e) {
            reportError(blockName, ERROR_OPERATION_FAILED,
                    "Could not add the view to the container: " + e.getMessage());
            return false;
        }
    }

    private void detachManagedView(View view) {
        FrameLayout oldWrapper = overlayWrappers.remove(view);
        if (oldWrapper != null) {
            overlayRoots.remove(oldWrapper);
            if (oldWrapper.getParent() instanceof ViewGroup) {
                ((ViewGroup) oldWrapper.getParent()).removeView(oldWrapper);
            }
            if (view.getParent() == oldWrapper) {
                oldWrapper.removeView(view);
            }
        }
        LinearLayout oldLayer = layerContainers.remove(view);
        if (oldLayer != null) {
            if (oldLayer.getParent() instanceof ViewGroup) {
                ((ViewGroup) oldLayer.getParent()).removeView(oldLayer);
            }
            if (view.getParent() == oldLayer) {
                oldLayer.removeView(view);
            }
        }
    }

    private View managedRoot(View view) {
        FrameLayout wrapper = overlayWrappers.get(view);
        if (wrapper != null) {
            return wrapper;
        }
        LinearLayout layer = layerContainers.get(view);
        if (layer != null) {
            return layer;
        }
        return view;
    }

    private void applyOverlayLayoutParams(View view, double[] margins, int gravity) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw == null) {
            return;
        }
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            lp.setMargins(dpToPx(margins[0]), dpToPx(margins[1]), dpToPx(margins[2]), dpToPx(margins[3]));
        }
        if (raw instanceof FrameLayout.LayoutParams) {
            ((FrameLayout.LayoutParams) raw).gravity = gravity;
        } else if (raw instanceof LinearLayout.LayoutParams) {
            ((LinearLayout.LayoutParams) raw).gravity = gravity;
        } else if (raw instanceof RelativeLayout.LayoutParams) {
            applyRelativeGravity((RelativeLayout.LayoutParams) raw, gravity);
        }
        view.setLayoutParams(raw);
        view.requestLayout();
    }

    private void applyMarginsToView(View view, double[] margins) {
        ViewGroup.LayoutParams raw = view.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) raw).setMargins(
                    dpToPx(margins[0]), dpToPx(margins[1]), dpToPx(margins[2]), dpToPx(margins[3]));
            view.setLayoutParams(raw);
            view.requestLayout();
        }
    }

    private void applyRelativeGravity(RelativeLayout.LayoutParams lp, int gravity) {
        int absolute = Gravity.getAbsoluteGravity(gravity, View.LAYOUT_DIRECTION_LTR);
        int horizontal = absolute & Gravity.HORIZONTAL_GRAVITY_MASK;
        int vertical = absolute & Gravity.VERTICAL_GRAVITY_MASK;

        if (horizontal == Gravity.CENTER_HORIZONTAL) {
            lp.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
        } else if (horizontal == Gravity.LEFT) {
            lp.addRule(RelativeLayout.ALIGN_PARENT_LEFT, RelativeLayout.TRUE);
        } else if (horizontal == Gravity.RIGHT) {
            lp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT, RelativeLayout.TRUE);
        }

        if (vertical == Gravity.CENTER_VERTICAL) {
            lp.addRule(RelativeLayout.CENTER_VERTICAL, RelativeLayout.TRUE);
        } else if (vertical == Gravity.TOP) {
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
        } else if (vertical == Gravity.BOTTOM) {
            lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM, RelativeLayout.TRUE);
        }
    }

    private int firstOverlayIndex(ViewGroup target) {
        int first = -1;
        for (int i = 0; i < target.getChildCount(); i++) {
            if (overlayRoots.contains(target.getChildAt(i))) {
                first = i;
                break;
            }
        }
        return first;
    }

    private double[] parseMargins(String margin, String blockName) {
        if (margin == null) {
            return new double[]{0d, 0d, 0d, 0d};
        }
        String text = margin.trim();
        if (text.isEmpty()) {
            return new double[]{0d, 0d, 0d, 0d};
        }
        if ((text.startsWith("[") && text.endsWith("]"))
                || (text.startsWith("(") && text.endsWith(")"))) {
            text = text.substring(1, text.length() - 1).trim();
        }
        if (text.isEmpty()) {
            return new double[]{0d, 0d, 0d, 0d};
        }
        String[] parts = text.split("[\\s,;|]+");
        if (parts.length != 1 && parts.length != 2 && parts.length != 4) {
            reportError(blockName, ERROR_INVALID_MARGIN,
                    "Invalid margins \"" + margin + "\". Use dp values as \"all\", "
                            + "\"horizontal, vertical\" or \"left, top, right, bottom\".");
            return null;
        }
        double[] values = new double[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                double value = Double.parseDouble(parts[i].trim());
                if (Double.isNaN(value) || Double.isInfinite(value)) {
                    throw new NumberFormatException("not finite");
                }
                values[i] = value;
            }
        } catch (NumberFormatException e) {
            reportError(blockName, ERROR_INVALID_MARGIN,
                    "Invalid margins \"" + margin + "\". Use numbers in dp, for example "
                            + "\"10\" or \"5, 10, 5, 10\".");
            return null;
        }

        if (values.length == 1) {
            double all = values[0];
            return new double[]{all, all, all, all};
        }
        if (values.length == 2) {
            return new double[]{values[0], values[1], values[0], values[1]};
        }
        return new double[]{values[0], values[1], values[2], values[3]};
    }

    private int dpToPx(double dp) {
        return (int) (dp * density);
    }

    private int getLeftInternal(View view) {
        ensureMeasured(view);
        return (int) (view.getLeft() / density);
    }

    private int getTopInternal(View view) {
        ensureMeasured(view);
        return (int) (view.getTop() / density);
    }

    private int getRightInternal(View view) {
        ensureMeasured(view);
        int right = view.getRight();
        if (right == 0 && view.getLeft() == 0) {
            int width = view.getWidth();
            if (width == 0) {
                width = view.getMeasuredWidth();
            }
            right = view.getLeft() + width;
        }
        return (int) (right / density);
    }

    private int getBottomInternal(View view) {
        ensureMeasured(view);
        int bottom = view.getBottom();
        if (bottom == 0 && view.getTop() == 0) {
            int height = view.getHeight();
            if (height == 0) {
                height = view.getMeasuredHeight();
            }
            bottom = view.getTop() + height;
        }
        return (int) (bottom / density);
    }

    private void setPositionInternal(AndroidViewComponent component, int xDp, int yDp, String blockName) {
        View view = viewOf(component, blockName);
        if (view == null) {
            return;
        }
        ensureMeasured(view);
        int px = dpToPx(xDp);
        int py = dpToPx(yDp);
        int width = view.getWidth();
        int height = view.getHeight();
        if (width == 0) {
            width = view.getMeasuredWidth();
        }
        if (height == 0) {
            height = view.getMeasuredHeight();
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp != null) {
            if (width == 0 && lp.width > 0) {
                width = lp.width;
            }
            if (height == 0 && lp.height > 0) {
                height = lp.height;
            }
        }
        view.setLeft(px);
        view.setRight(px + width);
        view.setTop(py);
        view.setBottom(py + height);
    }

    private void ensureMeasured(View view) {
        if (view == null) {
            return;
        }
        int width = view.getWidth();
        int height = view.getHeight();
        if (width != 0 && height != 0) {
            return;
        }
        try {
            view.measure(
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        } catch (Exception e) {
            return;
        }
        ViewGroup.LayoutParams lp = view.getLayoutParams();
        if (lp == null) {
            return;
        }
        boolean changed = false;
        if (width == 0 && lp.width <= 0 && view.getMeasuredWidth() > 0) {
            lp.width = view.getMeasuredWidth();
            changed = true;
        }
        if (height == 0 && lp.height <= 0 && view.getMeasuredHeight() > 0) {
            lp.height = view.getMeasuredHeight();
            changed = true;
        }
        if (changed) {
            view.setLayoutParams(lp);
        }
    }

    private View viewOf(AndroidViewComponent component, String blockName) {
        if (component == null) {
            reportError(blockName, ERROR_INVALID_CONTAINER, "A component is required.");
            return null;
        }
        try {
            View view = component.getView();
            if (view == null) {
                reportError(blockName, ERROR_INVALID_CONTAINER, "The component has no view.");
                return null;
            }
            return view;
        } catch (Exception e) {
            reportError(blockName, ERROR_INVALID_CONTAINER,
                    "Could not read the component view: " + e.getMessage());
            return null;
        }
    }

    private boolean isDescendantOf(View view, View ancestor) {
        if (view == ancestor) {
            return true;
        }
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent == ancestor) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    private void reportError(String blockName, int errorCode, String message) {
        Log.w(TAG, blockName + ": " + message);
        form.dispatchErrorOccurredEvent(this, blockName, ErrorMessages.ERROR_EXTENSION_ERROR,
                errorCode, COMPONENT_NAME, message);
    }
}
