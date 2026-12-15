package com.example.demo.di;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

// ===== LAB 3 | COMPULSORY: This deliberately uses ALL FOUR injection points in ONE managed bean. =====
@Component
public class InjectionDemo {
    private final List<String> sequence = new ArrayList<>();
    // ===== LAB 3 | COMPULSORY / CONSTRUCTOR INJECTION: final field populated when the object is constructed. =====
    private final DemoDependency constructorDependency;

    // ===== LAB 3 | COMPULSORY / FIELD INJECTION: Spring assigns this field after construction, before configuration methods. =====
    @Autowired
    private DemoDependency fieldDependency;

    // ===== LAB 3 | COMPULSORY / SETTER INJECTION: the @Autowired setter below will supply this dependency. =====
    private DemoDependency setterDependency;
    // ===== LAB 3 | COMPULSORY / METHOD INJECTION: the @Autowired regular method below will supply this dependency. =====
    private DemoDependency methodDependency;

    // ===== LAB 3 | COMPULSORY / ORDER STEP 1: constructor runs first; log the observation here. =====
    public InjectionDemo(DemoDependency dependency) {
        this.constructorDependency = dependency;
        sequence.add("1 constructor");
    }

    // ===== LAB 3 | COMPULSORY / ORDER STEP 2: field is already non-null when Spring invokes this setter. =====
    @Autowired
    public void setSetterDependency(DemoDependency dependency) {
        if (fieldDependency == null)
            throw new IllegalStateException("Field must be injected before configuration methods");
        // ===== LAB 3 | COMPULSORY / FIELD-ORDER EVIDENCE: record that field injection was observed before the setter. =====
        sequence.add("2 field (verified before setter)");
        this.setterDependency = dependency;
        sequence.add("3 setter");
    }

    // ===== LAB 3 | COMPULSORY / METHOD INJECTION: ordinary @Autowired method; trace its invocation. =====
    @Autowired
    public void configureOtherDependency(DemoDependency dependency) {
        this.methodDependency = dependency;
        sequence.add("4 method");
    }

    // ===== LAB 3 | COMPULSORY / ORDER PROOF: called after injection; verify all four fields and print observed sequence (setter/method order is implementation-dependent). =====
    @PostConstruct
    void reportOrder() {
        if (constructorDependency == null || fieldDependency == null ||
                setterDependency == null || methodDependency == null)
            throw new IllegalStateException("Missing injection point");
        System.out.println("INJECTION DEMO: " + String.join(" -> ", sequence));
    }

    // ===== LAB 3 | COMPULSORY / TEST SUPPORT: expose the exact observed injection trace for assertions. =====
    public List<String> getObservedSequence() {
        return List.copyOf(sequence);
    }
}
