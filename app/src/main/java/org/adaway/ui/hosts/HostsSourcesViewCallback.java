package org.adaway.ui.hosts;

import android.content.Context;

import org.adaway.db.entity.HostsSource;

/**
 * This interface is the callback for hosts sources view actions.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public interface HostsSourcesViewCallback {
    /**
     * Toggle source enabled state.
     *
     * @param source The source to toggle.
     */
    void toggleEnabled(HostsSource source);

    /**
     * Edit source.
     *
     * @param source The source to edit.
     */
    void edit(HostsSource source);

    /**
     * Check if a source is permanent and cannot be deleted or disabled.
     *
     * @param source The source to check.
     * @return {@code true} if the source is permanent, {@code false} otherwise.
     */
    boolean isPermanentSource(HostsSource source);

    /**
     * Get the context.
     *
     * @return The context.
     */
    Context getContext();
}
