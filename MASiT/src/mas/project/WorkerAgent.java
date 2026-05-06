package mas.project;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.*;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;
import jade.lang.acl.UnreadableException;

public class WorkerAgent extends Agent {

    @Override
    protected void setup() {
        System.out.println(getLocalName() + " started.");

        registerService("task-executor", "task-executor");

        addBehaviour(new CyclicBehaviour() {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    if (msg.getPerformative() == ACLMessage.REQUEST &&
                            "task".equals(msg.getConversationId())) {
                        try {
                            Task task = (Task) msg.getContentObject();
                            System.out.println(getLocalName() + " отримав " + task);

                            // Імітація виконання
                            long delay = task.getComplexity() * 1000L;
                            Thread.sleep(delay);

                            // Відправка результату менеджеру
                            ACLMessage reply = msg.createReply();
                            reply.setPerformative(ACLMessage.INFORM);
                            reply.setContent("Задача " + task.getId() + " виконана за " + delay + " мс");
                            send(reply);

                            // Повідомлення монітору (якщо є)
                            ACLMessage monitorMsg = new ACLMessage(ACLMessage.INFORM);
                            monitorMsg.setOntology("task-status");
                            monitorMsg.setConversationId("status-update");
                            monitorMsg.setContent(getLocalName() + " завершив " + task);
                            monitorMsg.addReceiver(getAID("monitor"));
                            send(monitorMsg);

                        } catch (UnreadableException | InterruptedException e) {
                            e.printStackTrace();
                        }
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
}
