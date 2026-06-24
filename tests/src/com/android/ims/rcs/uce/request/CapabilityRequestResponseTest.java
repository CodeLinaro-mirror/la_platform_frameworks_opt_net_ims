/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.ims.rcs.uce.request;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;

import android.net.Uri;
import android.telephony.ims.RcsContactTerminatedReason;
import android.telephony.ims.RcsContactUceCapability;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.SmallTest;

import com.android.ims.ImsTestBase;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class CapabilityRequestResponseTest extends ImsTestBase {

    private CapabilityRequestResponse mResponse;

    @Before
    public void setUp() throws Exception {
        super.setUp();
        mResponse = new CapabilityRequestResponse();
    }

    @After
    public void tearDown() throws Exception {
        super.tearDown();
    }

    @Test
    @SmallTest
    public void testGetTerminatedResourcesReturnsCopy() {
        Uri contact = Uri.parse("sip:test");
        String reason = "deactivated";
        RcsContactTerminatedReason terminatedReason =
                new RcsContactTerminatedReason(contact, reason);
        List<RcsContactTerminatedReason> list = new ArrayList<>();
        list.add(terminatedReason);

        mResponse.addTerminatedResource(list);

        List<RcsContactUceCapability> terminatedResources1 = mResponse.getTerminatedResources();
        List<RcsContactUceCapability> terminatedResources2 = mResponse.getTerminatedResources();

        // Verify it's not the same instance
        assertNotSame(terminatedResources1, terminatedResources2);

        // Verify content
        assertEquals(1, terminatedResources1.size());
        assertEquals(contact, terminatedResources1.get(0).getContactUri());

        // Verify that modifying the backing list via addTerminatedResource doesn't
        // cause ConcurrentModificationException when iterating over the previously
        // obtained list, and the obtained list remains unchanged.
        for (RcsContactUceCapability cap : terminatedResources1) {
            // Use the variable to satisfy Error Prone
            assertNotNull(cap);

            // Simulate concurrent modification by Binder thread
            Uri contact2 = Uri.parse("sip:test2");
            RcsContactTerminatedReason terminatedReason2 =
                    new RcsContactTerminatedReason(contact2, reason);
            List<RcsContactTerminatedReason> list2 = new ArrayList<>();
            list2.add(terminatedReason2);
            mResponse.addTerminatedResource(list2);
        }

        // The snapshot should still have size 1
        assertEquals(1, terminatedResources1.size());
        // But the response should now have 2
        assertEquals(2, mResponse.getTerminatedResources().size());
    }

    @Test
    @SmallTest
    public void testGetUpdatedContactCapabilityReturnsCopy() {
        Uri contact = Uri.parse("sip:test");
        RcsContactUceCapability capability = new RcsContactUceCapability.PresenceBuilder(
                contact, RcsContactUceCapability.SOURCE_TYPE_NETWORK,
                RcsContactUceCapability.REQUEST_RESULT_FOUND).build();
        List<RcsContactUceCapability> list = new ArrayList<>();
        list.add(capability);

        mResponse.addUpdatedCapabilities(list);

        List<RcsContactUceCapability> updatedCaps1 = mResponse.getUpdatedContactCapability();
        List<RcsContactUceCapability> updatedCaps2 = mResponse.getUpdatedContactCapability();

        assertNotSame(updatedCaps1, updatedCaps2);
        assertEquals(1, updatedCaps1.size());

        for (RcsContactUceCapability cap : updatedCaps1) {
            assertNotNull(cap);

            Uri contact2 = Uri.parse("sip:test2");
            RcsContactUceCapability capability2 = new RcsContactUceCapability.PresenceBuilder(
                    contact2, RcsContactUceCapability.SOURCE_TYPE_NETWORK,
                    RcsContactUceCapability.REQUEST_RESULT_FOUND).build();
            List<RcsContactUceCapability> list2 = new ArrayList<>();
            list2.add(capability2);
            mResponse.addUpdatedCapabilities(list2);
        }

        assertEquals(1, updatedCaps1.size());
        assertEquals(2, mResponse.getUpdatedContactCapability().size());
    }

    @Test
    @SmallTest
    public void testGetRemoteCapabilityReturnsCopy() {
        Set<String> caps = new HashSet<>();
        caps.add("feature1");
        mResponse.setRemoteCapabilities(caps);

        Set<String> remoteCaps1 = mResponse.getRemoteCapability();
        Set<String> remoteCaps2 = mResponse.getRemoteCapability();

        assertNotSame(remoteCaps1, remoteCaps2);
        assertEquals(1, remoteCaps1.size());

        for (String cap : remoteCaps1) {
            assertNotNull(cap);

            Set<String> caps2 = new HashSet<>();
            caps2.add("feature2");
            mResponse.setRemoteCapabilities(caps2);
        }

        assertEquals(1, remoteCaps1.size());
        assertEquals(2, mResponse.getRemoteCapability().size());
    }
}
