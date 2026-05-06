package mas.project;

import jade.core.AID;
import jade.core.Agent;
import jade.core.behaviours.OneShotBehaviour;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.UnreadableException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ManagerAgent extends Agent {

    private final List<AID> workers = new ArrayList<>();
    private final Random random = new Random();

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started.");

        registerService("task-distribution", "task-manager");

        addBehaviour(new OneShotBehaviour() {
            @Override
            public void action() {
                discoverWorkers();
                generateAndSendTasks(10);
            }
        });

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.INFORM) {
                        System.out.println(getLocalName() + " отримав результат: " + msg.getContent());
                    }
                } else {
                    block();
                }
            }
        });
    }

    private void registerService(String serviceName, String type) {
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());

        ServiceDescription sd = new ServiceDescription();
        sd.setType(type);
        sd.setName(serviceName);
        dfd.addServices(sd);

        try {
            DFService.register(this, dfd);
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    private void discoverWorkers() {
        DFAgentDescription template = new DFAgentDescription();
        ServiceDescription sd = new ServiceDescription();
        sd.setType("task-executor");
        template.addServices(sd);

        try {
            DFAgentDescription[] result = DFService.search(this, template);
            workers.clear();
            for (DFAgentDescription d : result) {
                workers.add(d.getName());
            }
            System.out.println(getLocalName() + " знайшов " + workers.size() + " виконавців.");
        } catch (FIPAException e) {
            e.printStackTrace();
        }
    }

    private void generateAndSendTasks(int count) {
        if (workers.isEmpty()) {
            System.out.println("Немає доступних виконавців!");
            return;
        }

        for (int i = 1; i <= count; i++) {
            Task task = new Task("Task #" + i, random.nextInt(5) + 1);
            AID worker = workers.get(random.nextInt(workers.size()));

            ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
            msg.addReceiver(worker);
            msg.setOntology("task-management");
            msg.setConversationId("task");
            try {
                msg.setContentObject(task);
            } catch (IOException e) {
                e.printStackTrace();
            }

            System.out.println(getLocalName() + " надсилає " + task + " до " + worker.getLocalName());
            send(msg);
        }
    }
}
