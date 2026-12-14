//
// MIT License
//
// Copyright (c) 2024 Incendo
//
// Permission is hereby granted, free of charge, to any person obtaining a copy
// of this software and associated documentation files (the "Software"), to deal
// in the Software without restriction, including without limitation the rights
// to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
// copies of the Software, and to permit persons to whom the Software is
// furnished to do so, subject to the following conditions:
//
// The above copyright notice and this permission notice shall be included in all
// copies or substantial portions of the Software.
//
// THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
// IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
// FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
// AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
// LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
// OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
// SOFTWARE.
//
package org.incendo.cloud;

import java.util.Objects;
import org.incendo.cloud.caption.CaptionProvider;
import org.incendo.cloud.caption.CaptionRegistry;
import org.incendo.cloud.caption.StandardCaptionKeys;
import org.incendo.cloud.caption.StandardCaptionsProvider;
import org.incendo.cloud.description.Description;
import org.incendo.cloud.meta.CommandMeta;
import org.incendo.cloud.parser.flag.CommandFlag;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static org.incendo.cloud.parser.standard.IntegerParser.integerParser;

class CommandTest {

    @Test
    void noArguments() {
        assertThat(
                Command
                        .newBuilder("test", CommandMeta.empty())
                        .build()
                        .components()
                        .size()
        ).isEqualTo(1);
    }

    @Test
    void localizesFlagDescriptionForTheSender() {
        final Command<String> command = Command.<String>newBuilder("test", CommandMeta.empty())
                .flag(CommandFlag.<String>builder("verbose"))
                .build();
        final Description description = Objects.requireNonNull(command.flagComponent()).description();
        final CaptionRegistry<String> captions = CaptionRegistry.<String>captionRegistry()
                .registerProvider(new StandardCaptionsProvider<>())
                .registerProvider(CaptionProvider.forCaption(
                        StandardCaptionKeys.ARGUMENT_FLAGS_DESCRIPTION,
                        sender -> "de".equals(sender) ? "Befehlsoptionen" : null
                ));

        assertThat(description.textDescription()).isEqualTo("Command flags");
        assertThat(description.textDescription(captions, "en")).isEqualTo("Command flags");
        assertThat(description.textDescription(captions, "de")).isEqualTo("Befehlsoptionen");
        assertThat(Description.of("Plain text").textDescription(captions, "de")).isEqualTo("Plain text");
    }

    @Test
    void ensureOrdering() {
        Assertions.assertThrows(IllegalArgumentException.class, () ->
                Command.newBuilder("test", CommandMeta.empty())
                        .optional("something", integerParser())
                        .required("somethingelse", integerParser())
                        .build()
        );
    }
}
